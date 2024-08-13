package com.sharefable.api.transport.req;

import com.sharefable.api.transport.GenerateTSDef;
import com.sharefable.api.transport.JobProcessingStatus;
import com.sharefable.api.transport.LlmJobInfo;

import java.util.Optional;

@GenerateTSDef
public record ReqUpdateJob(Long id, JobProcessingStatus status, Optional<String> failureReason,
                           LlmJobInfo jobInfo) {
}
