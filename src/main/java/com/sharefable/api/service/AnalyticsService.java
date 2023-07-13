package com.sharefable.api.service;

import com.sharefable.api.config.FirehoseConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.firehose.FirehoseClient;
import software.amazon.awssdk.services.firehose.model.PutRecordRequest;
import software.amazon.awssdk.services.firehose.model.Record;

@Service
@Slf4j
public class AnalyticsService {
    private final FirehoseClient firehoseClient;
    private final FirehoseConfig firehoseConfig;

    @Autowired
    AnalyticsService(FirehoseClient firehoseClient, FirehoseConfig firehoseConfig) {
        this.firehoseClient = firehoseClient;
        this.firehoseConfig = firehoseConfig;
    }

    public void sendEventsToFirehose(String userEventLogs) {
        try {
            Record record = Record.builder()
                    .data(SdkBytes.fromUtf8String(userEventLogs))
                    .build();

            PutRecordRequest putRecordRequest = PutRecordRequest.builder()
                    .deliveryStreamName(firehoseConfig.getName())
                    .record(record)
                    .build();
            firehoseClient.putRecord(putRecordRequest);
        } catch (Exception e) {
            e.printStackTrace();
            log.warn("Something wrong while sending data to firehose");
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong while sending data to firehose");
        }
    }
}
