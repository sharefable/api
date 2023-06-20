package com.sharefable.api.service;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.SendMessageRequest;
import com.amazonaws.services.sqs.model.SendMessageResult;
import com.sharefable.api.entity.MediaProcessingInfo;
import com.sharefable.api.repo.MediaProcessingInfoRepo;
import com.sharefable.api.transport.MediaProcessingState;
import com.sharefable.api.transport.ReqMediaProcess;
import com.sharefable.api.transport.RespMediaProcessingInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Service
@Slf4j
public class MediaProcessingInfoService {
    private final MediaProcessingInfoRepo repo;
    private final AmazonSQS sqsClient;
    private final QMsgService qMsgService;

    @Autowired
    public MediaProcessingInfoService(MediaProcessingInfoRepo repo, AmazonSQS sqsClient, QMsgService qMsgService) {
        this.repo = repo;
        this.sqsClient = sqsClient;
        this.qMsgService = qMsgService;
    }

    @Transactional
    public RespMediaProcessingInfo sendForProcessing(ReqMediaProcess body) {
        String qualifiedFilePath;
        if (body.getQualifiedPath().isPresent()) {
            qualifiedFilePath = body.getQualifiedPath().get();
        } else {
            log.error("Can't send process request as filepath is present");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File path not legal");
        }

        MediaProcessingInfo info = MediaProcessingInfo.builder()
            .processingStatus(MediaProcessingState.Touched)
            .qualifiedFilePath(qualifiedFilePath)
            .fullFilePath(body.getPath())
            .retryCount(0)
            .build();

        MediaProcessingInfo savedInfo = repo.save(info);

        SendMessageRequest msgReq = qMsgService.msgStartProcessingVideoFile(Map.of(
            "key", qualifiedFilePath,
            "fullPath", body.getPath(),
            "action", "CONVERT_TO_MP4",
            "addExtensionInNewFile", "mp4"
        ));

        SendMessageResult sendMessageResult = sqsClient.sendMessage(msgReq);
        log.debug("Message {} posted in sqs", sendMessageResult.getMessageId());
        RespMediaProcessingInfo respObj = RespMediaProcessingInfo.from(savedInfo);
        respObj.setTranscodedFilePath(respObj.getFullFilePath() + ".mp4");
        return respObj;
    }
}
