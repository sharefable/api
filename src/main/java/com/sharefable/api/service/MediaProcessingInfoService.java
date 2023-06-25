package com.sharefable.api.service;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.SendMessageRequest;
import com.amazonaws.services.sqs.model.SendMessageResult;
import com.sharefable.api.entity.Job;
import com.sharefable.api.repo.JobRepo;
import com.sharefable.api.transport.JobProcessingStatus;
import com.sharefable.api.transport.JobType;
import com.sharefable.api.transport.MediaEntityAssetInfo;
import com.sharefable.api.transport.VideoTranscodingJobInfo;
import com.sharefable.api.transport.req.ReqMediaProcess;
import com.sharefable.api.transport.resp.RespMediaProcessingInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Slf4j
public class MediaProcessingInfoService {
    private final JobRepo repo;
    private final AmazonSQS sqsClient;
    private final QMsgService qMsgService;
    private final EntityHoldingService entityHoldingService;

    @Autowired
    public MediaProcessingInfoService(JobRepo repo, AmazonSQS sqsClient, QMsgService qMsgService, EntityHoldingService entityHoldingService) {
        this.repo = repo;
        this.sqsClient = sqsClient;
        this.qMsgService = qMsgService;
        this.entityHoldingService = entityHoldingService;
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

        String processedFilePath = body.getPath() + "." + "mp4";

        VideoTranscodingJobInfo jobInfo = VideoTranscodingJobInfo.builder()
            .sourceFilePath(body.getPath())
            .sub("CONVERT_TO_MP4")
            .key(qualifiedFilePath)
            .processedFilePath(processedFilePath)
            .build();

        Job job = Job.builder()
            .jobType(JobType.IMG_RESIZING)
            .jobKey(qualifiedFilePath)
            .processingStatus(JobProcessingStatus.Touched)
            .info(jobInfo)
            .build();
        Job savedJob = repo.save(job);

        entityHoldingService.addAssociation(
            body.getAssn(),
            qualifiedFilePath,
            MediaEntityAssetInfo.builder()
                .fullFilePaths(new String[]{body.getPath(), processedFilePath})
                .build()
        );

        SendMessageRequest msgReq = qMsgService.postMessage(jobInfo.getType(), jobInfo);
        SendMessageResult sendMessageResult = sqsClient.sendMessage(msgReq);
        log.debug("Message {} posted in sqs", sendMessageResult.getMessageId());
        return RespMediaProcessingInfo.builder()
            .processingState(JobProcessingStatus.Touched)
            .fullFilePath(body.getPath())
            .id(savedJob.getId())
            .transcodedFilePath(processedFilePath)
            .createdAt(savedJob.getCreatedAt())
            .updatedAt(savedJob.getUpdatedAt())
            .build();
    }
}
