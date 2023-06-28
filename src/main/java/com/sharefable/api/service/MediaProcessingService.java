package com.sharefable.api.service;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.SendMessageRequest;
import com.amazonaws.services.sqs.model.SendMessageResult;
import com.sharefable.api.common.Utils;
import com.sharefable.api.entity.EntityHolding;
import com.sharefable.api.entity.Job;
import com.sharefable.api.repo.JobRepo;
import com.sharefable.api.transport.*;
import com.sharefable.api.transport.req.ReqMediaProcessing;
import com.sharefable.api.transport.resp.RespMediaProcessingInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
@Slf4j
public class MediaProcessingService {
    private final JobRepo repo;
    private final AmazonSQS sqsClient;
    private final QMsgService qMsgService;
    private final EntityHoldingService entityHoldingService;

    @Autowired
    public MediaProcessingService(JobRepo repo, AmazonSQS sqsClient, QMsgService qMsgService, EntityHoldingService entityHoldingService) {
        this.repo = repo;
        this.sqsClient = sqsClient;
        this.qMsgService = qMsgService;
        this.entityHoldingService = entityHoldingService;
    }

    private String getKeyPath(ReqMediaProcessing body) {
        String keyPath = Utils.formKeyFromObjectUrl(body.getPath(), 255);
        if (StringUtils.isBlank(keyPath)) {
            log.error("Can't send process request as keyPath can't be formed");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File path not legal");
        }
        return keyPath;
    }

    private Job submitJob(String keyPath, JobType jobType, JobProcessingInfo jobInfo) {
        Job job = Job.builder()
                .jobType(jobType)
                .jobKey(keyPath)
                .processingStatus(JobProcessingStatus.Touched)
                .info(jobInfo)
                .build();
        Job savedJob = repo.save(job);


        SendMessageRequest msgReq = qMsgService.getProducibleMsg(jobInfo.getType(), jobInfo);
        SendMessageResult sendMessageResult = sqsClient.sendMessage(msgReq);
        log.debug("Message {} posted in sqs", sendMessageResult.getMessageId());
        return savedJob;
    }

    @Transactional
    public RespMediaProcessingInfo transcodeVideoForStreaming(ReqMediaProcessing body) {
        String keyPath = getKeyPath(body);
        String processedFilePath = body.getPath() + "." + "mp4";

        VideoTranscodingJobInfo jobInfo = VideoTranscodingJobInfo.builder()
                .sourceFilePath(body.getPath())
                .sub("CONVERT_TO_MP4")
                .key(keyPath)
                .processedFilePath(processedFilePath)
                .build();

        entityHoldingService.addAssociation(
                body.getAssn(),
                keyPath,
                MediaTypeEntityHolding.builder()
                        .fullFilePaths(new String[]{body.getPath(), processedFilePath})
                        .build()
        );

        Job submittedJob = submitJob(keyPath, JobType.TRANSCODE_VIDEO, jobInfo);

        return RespMediaProcessingInfo.builder()
                .processingState(JobProcessingStatus.Touched)
                .originalFilePath(body.getPath())
                .jobId(submittedJob.getId())
                .processedFilePath(processedFilePath)
                .createdAt(submittedJob.getCreatedAt())
                .updatedAt(submittedJob.getUpdatedAt())
                .build();
    }

    @Transactional
    public RespMediaProcessingInfo resizeImage(ReqMediaProcessing body) {
        String keyPath = getKeyPath(body);

        String originalFilePath = body.getPath();
        String resolution = "720";
        String processedFilePath = Utils.appendSuffixAfterFilename(originalFilePath, resolution);

        ImgResizingJobInfo jobInfo = ImgResizingJobInfo.builder()
                .sourceFilePath(originalFilePath)
                .processedFilePath(processedFilePath)
                .key(keyPath)
                .resolution(resolution)
                .build();

        entityHoldingService.addAssociation(
                body.getAssn(),
                keyPath,
                MediaTypeEntityHolding.builder()
                        .fullFilePaths(new String[]{originalFilePath, processedFilePath})
                        .build()
        );

        Job submittedJob = submitJob(keyPath, JobType.RESIZE_IMG, jobInfo);

        return RespMediaProcessingInfo.builder()
                .processingState(JobProcessingStatus.Touched)
                .originalFilePath(body.getPath())
                .jobId(submittedJob.getId())
                .processedFilePath(processedFilePath)
                .createdAt(submittedJob.getCreatedAt())
                .updatedAt(submittedJob.getUpdatedAt())
                .build();
    }

    public void deleteTourAsset(Long tourId) {
        Optional<EntityHolding> maybeEntityHolding = entityHoldingService.getAssociation(tourId);
        if (maybeEntityHolding.isEmpty()) {
            log.warn("Entity holdings of tour {} is not present, proceeding with only deletion", tourId);
            return;
        }
        log.warn("Entity holdings of tour {} is present, proceeding with sqa & deletion", tourId);
        EntityHolding entityHolding = maybeEntityHolding.get();
        MediaTypeEntityHolding miTypeEntity = (MediaTypeEntityHolding) entityHolding.getInfo();
        String[] info = miTypeEntity.getFullFilePaths();
        String key = Utils.formKeyFromObjectUrl(info[0], 255);
        DeleteAssetJobInfo deleteJobInfo = DeleteAssetJobInfo.builder()
                .key(key)
                .filePath(String.join(",", info))
                .build();
        submitJob(key, JobType.DELETE_ASSET, deleteJobInfo);
    }
}
