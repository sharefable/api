package com.sharefable.analytics.controller.v1;

import com.sharefable.Routes;
import com.sharefable.analytics.entity.Activity;
import com.sharefable.analytics.entity.ActivityBase;
import com.sharefable.analytics.entity.ActivityDt;
import com.sharefable.analytics.repo.ActivityDtRepo;
import com.sharefable.analytics.repo.ActivityRepo;
import com.sharefable.analytics.transport.InActivityLog;
import com.sharefable.analytics.transport.LogForEntityCategory;
import com.sharefable.analytics.transport.LogForEntityType;
import com.sharefable.analytics.transport.ReqActivityLog;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;

@RestController
@RequestMapping(Routes.API_V1)
@RequiredArgsConstructor
public class ActivityLogController {

  private final ActivityRepo activityRepo;
  private final ActivityDtRepo activityDtRepo;

  private int getPrefixNoForEntityType(LogForEntityType type) {
    return switch (type) {
      case Tour -> 100;
      case DemoHub -> 101;
    };
  }

  // TODO
  // 1. Send the same data to s3 via firehose
  // 2. Encoded entity id to be taken care of
  // la -> log activity
  @RequestMapping(value = "/la", method = RequestMethod.POST, produces = MediaType.TEXT_PLAIN_VALUE)
  public String saveActivity(@RequestBody ReqActivityLog activities) {
    ArrayList<Activity> activityLog = new ArrayList<>();
    ArrayList<ActivityDt> activityDtLog = new ArrayList<>();

    for (InActivityLog log : activities.getLogs()) {
      ActivityBase activity = getActivityBase(log);

      if (log.getEntityCategory() == LogForEntityCategory.ac) {
        assert activity instanceof Activity;
        activityLog.add((Activity) activity);
      } else {
        assert activity instanceof ActivityDt;
        ActivityDt dt = (ActivityDt) activity;
        dt.setTargetId(log.getTargetId());
        activityDtLog.add(dt);
      }
    }

    activityRepo.saveAll(activityLog);
    activityDtRepo.saveAll(activityDtLog);

    return "ok";
  }

  @NotNull
  private ActivityBase getActivityBase(InActivityLog log) {
    ActivityBase activity = switch (log.getEntityCategory()) {
      case ac -> new Activity();
      case acdt -> new ActivityDt();
    };

    Long encEntityId = Long.parseLong(getPrefixNoForEntityType(log.getEntityType()) + log.getEntityId().toString());
    activity.setEventTime(log.getEventTime());
    activity.setEncEntityId(encEntityId);
    activity.setEvent(log.getEvent());
    activity.setAid(log.getAid());
    activity.setIngestionTime(Timestamp.from(Instant.now()));
    activity.setSid(log.getSid());
    activity.setMetric1(log.getOffset());
    activity.setTz(log.getTz());
    activity.setPayload(log.getPayload());
    return activity;
  }
}
