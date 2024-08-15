package com.sharefable.api.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sharefable.api.entity.Job;
import com.sharefable.api.repo.JobRepo;
import com.sharefable.api.transport.LlmJobProcessingInfo;
import com.sharefable.api.transport.req.ReqUpdateJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Slf4j
@RequiredArgsConstructor
public class JobService {
  private final JobRepo jobRepo;
  private final ObjectMapper mapper = new ObjectMapper();

  @Transactional
  public Job getJob(Long id) {
    return jobRepo.findById(id).orElse(null);
  }

  @Transactional
  public Job updateFatJob(ReqUpdateJob body) {
    Job job = jobRepo.findById(body.id()).orElseThrow(() ->
      new ResponseStatusException(HttpStatus.NOT_FOUND, String.format("Job with id %d not found", body.id())));

    if (body.jobInfo().isPresent()) {
      LlmJobProcessingInfo llmJobInfoReq = mapper.convertValue(body.jobInfo().get(), LlmJobProcessingInfo.class);
      LlmJobProcessingInfo llmJobInfoSaved =
        job.getInfo() == null
          ? LlmJobProcessingInfo.builder().build()
          : mapper.convertValue(job.getInfo(), LlmJobProcessingInfo.class);

      if (llmJobInfoReq.getMetaJob() != null) llmJobInfoSaved.setMetaJob(llmJobInfoReq.getMetaJob());
      if (llmJobInfoReq.getErr() != null) llmJobInfoSaved.setErr(llmJobInfoReq.getErr());
      if (llmJobInfoReq.getOp() != null) llmJobInfoSaved.setOp(llmJobInfoReq.getOp());
      if (llmJobInfoReq.getIp() != null) llmJobInfoSaved.setIp(llmJobInfoReq.getIp());
      if (llmJobInfoReq.getIexec() != null) llmJobInfoSaved.setIexec(llmJobInfoReq.getIexec());
      if (llmJobInfoReq.getMetaClient() != null) llmJobInfoSaved.setMetaClient(llmJobInfoReq.getMetaClient());
      job.setInfo(llmJobInfoSaved);
    }

    body.failureReason().ifPresent(job::setFailureReason);
    body.status().ifPresent(job::setProcessingStatus);

    return jobRepo.save(job);
  }
}
