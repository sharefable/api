package com.sharefable.api.controller.v1;

import com.sharefable.Routes;
import com.sharefable.api.common.ApiResp;
import com.sharefable.api.entity.Job;
import com.sharefable.api.service.JobService;
import com.sharefable.api.transport.req.ReqUpdateJob;
import com.sharefable.api.transport.resp.RespJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(Routes.API_V1)
@Slf4j
@RequiredArgsConstructor
public class ApiJobController {
  private final JobService jobService;

  @RequestMapping(value = Routes.UPDATE_LLM_JOB, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<RespJob> updateJob(@RequestBody ReqUpdateJob body) {
    Job job = jobService.updateFatJob(body);
    return ApiResp.<RespJob>builder().data(RespJob.from(job)).build();
  }

  @RequestMapping(value = Routes.GET_LLM_JOB, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<RespJob> getJob(@PathVariable("id") Long id) {
    Job job = jobService.getJob(id);
    return ApiResp.<RespJob>builder().data(job == null ? RespJob.Empty() : RespJob.from(job)).build();
  }

  @RequestMapping(value = Routes.UPDATE_JOB_FAT, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<Job> updateFatJob(@RequestBody ReqUpdateJob body) {
    Job job = jobService.updateFatJob(body);
    return ApiResp.<Job>builder().data(job).build();
  }

  @RequestMapping(value = Routes.GET_JOB_FAT, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<Job> getFatJob(@PathVariable("id") Long id) {
    Job job = jobService.getJob(id);
    return ApiResp.<Job>builder().data(job).build();
  }
}
