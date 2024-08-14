package com.sharefable.api.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sharefable.api.entity.Job;
import com.sharefable.api.repo.JobRepo;
import com.sharefable.api.transport.JobProcessingInfo;
import com.sharefable.api.transport.LlmJobInfo;
import com.sharefable.api.transport.LlmJobProcessingInfo;
import com.sharefable.api.transport.req.ReqUpdateJob;
import com.sharefable.api.transport.resp.RespJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class JobService {
  private final JobRepo jobRepo;
  private final ObjectMapper mapper = new ObjectMapper();

  public RespJob updateLlmJobByClient(ReqUpdateJob body) {
    return RespJob.from(commonUpdateJob(body));
  }

  public Job updateLlmJobByCrs(ReqUpdateJob body) {
    return commonUpdateJob(body);
  }

  public RespJob getJobByClient(Long id) {
    return RespJob.from(commonGetJob(id));
  }

  public Job getJobByCrs(Long id) {
    return commonGetJob(id);
  }

  @Transactional
  public Job commonGetJob(Long id) {
    Optional<Job> maybeJob = jobRepo.findById(id);
    return maybeJob.orElseGet(Job::new);
  }

  @Transactional
  protected Job commonUpdateJob(ReqUpdateJob body) {
    Optional<Job> maybeJob = jobRepo.findById(body.id());
    if (maybeJob.isEmpty()) {
      log.warn("No job present for this id {}", body.id());
      return new Job();
    }
    Job job = maybeJob.get();
    LlmJobInfo llmJobInfo = mapper.convertValue(body.jobInfo(), LlmJobInfo.class);
    JobProcessingInfo jobinfo = LlmJobProcessingInfo.builder()
      .ip(llmJobInfo.getIp())
      .metaClient(llmJobInfo.getMetaClient())
      .iexec(llmJobInfo.getIexec())
      .op(llmJobInfo.getOp())
      .err(llmJobInfo.getErr())
      .build();
    if (body.failureReason().isPresent()) {
      job.setFailureReason(body.failureReason().get());
    }
    job.setProcessingStatus(body.status());
    job.setInfo(jobinfo);

    return jobRepo.save(job);
  }
}
