package com.sharefable.api.transport.req;

import com.sharefable.api.transport.GenerateTSDef;
import com.sharefable.api.transport.JobProcessingStatus;

import java.util.Optional;

@GenerateTSDef
public record ReqUpdateJob(
  Long id,
  Optional<JobProcessingStatus> status,
  Optional<String> failureReason,
  Optional<Object> jobInfo) {
}
