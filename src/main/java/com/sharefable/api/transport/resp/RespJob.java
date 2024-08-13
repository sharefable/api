package com.sharefable.api.transport.resp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sharefable.api.common.Utils;
import com.sharefable.api.entity.Job;
import com.sharefable.api.transport.GenerateTSDef;
import com.sharefable.api.transport.JobProcessingStatus;
import com.sharefable.api.transport.JobType;
import com.sharefable.api.transport.LlmJobProcessingInfo;
import io.sentry.Sentry;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.InvocationTargetException;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Slf4j
@GenerateTSDef
public class RespJob extends ResponseBase {
  private Long id;
  private JobType jobType;
  private String jobKey;
  private JobProcessingStatus processingStatus;
  private String failureReason;
  private ClientSpecificJobInfo info;


  public static RespJob from(Job job) {
    try {
      RespJob respJob = (RespJob) Utils.fromEntityToTransportObject(job);
      LlmJobProcessingInfo jobInfo = (LlmJobProcessingInfo) job.getInfo();
      ClientSpecificJobInfo info = ClientSpecificJobInfo.builder()
        .ip(jobInfo.getIp())
        .metaClient(jobInfo.getMetaClient())
        .op(jobInfo.getOp())
        .err(jobInfo.getErr())
        .build();
      respJob.setInfo(info);
      return respJob;
    } catch (InstantiationException | IllegalAccessException | NoSuchMethodException |
             InvocationTargetException e) {
      log.error("Can't convert entity to transport object. Error: " + e.getMessage());
      Sentry.captureException(e);
      return Empty();
    }
  }

  public static RespJob Empty() {
    return new RespJob();
  }
}
