package com.sharefable.api.service;

import com.sharefable.api.transport.SlackEvents;
import com.sharefable.api.transport.req.ReqNfHook;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class NfHookService {

    private static Map<SlackEvents, Integer> events = new HashMap<>();
    private final QMsgService qMsgService;

    @Autowired
    public NfHookService(QMsgService qMsgService) {
        this.qMsgService = qMsgService;
    }

    public void isEventValid(ReqNfHook body) {
        Map<String, String> msgPayload = createMsgPayload(body);
        if (isEventPresent(body.eventName())) {
            qMsgService.sendSqsMessage("NF", msgPayload);
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event " + body.eventName() + " not found");
        }
    }

    private boolean isEventPresent(SlackEvents eventName) {
        events.put(SlackEvents.EBOOK_DOWNLOAD, 1);
        return events.containsKey(eventName);
    }

    private Map<String, String> createMsgPayload(ReqNfHook body) {
        Map<String, String> msgPayload = new HashMap<>();
        msgPayload.put("eventName", body.eventName().toString());
        msgPayload.put("firstName", body.payload().firstName());
        msgPayload.put("emailId", body.payload().email());
        return msgPayload;
    }
}
