package com.sharefable.analytics.controller.v1;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sharefable.Routes;
import com.sharefable.analytics.common.DeviceAndGeoInfo;
import com.sharefable.analytics.entity.Activity;
import com.sharefable.analytics.entity.ActivityBase;
import com.sharefable.analytics.entity.ActivityDt;
import com.sharefable.analytics.repo.ActivityDtRepo;
import com.sharefable.analytics.repo.ActivityRepo;
import com.sharefable.analytics.repo.AidRichInfoRepo;
import com.sharefable.analytics.transport.InActivityLog;
import com.sharefable.analytics.transport.LogForEntityCategory;
import com.sharefable.analytics.transport.LogForEntityType;
import com.sharefable.analytics.transport.ReqActivityLog;
import io.sentry.Sentry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Map;

@RestController
@RequestMapping(Routes.API_V1)
@RequiredArgsConstructor
@Slf4j
public class ActivityLogController {

  private final ActivityRepo activityRepo;
  private final ActivityDtRepo activityDtRepo;
  private final AidRichInfoRepo aidRichInfoRepo;

  private final ObjectMapper objectMapper = new ObjectMapper();

  private int getPrefixNoForEntityType(LogForEntityType type) {
    return switch (type) {
      case Tour -> 100;
      case DemoHub -> 101;
    };
  }

  @Async
  public void updateDeviceAndGeoInformationFromHeader(String aid, Map<String, String> headers) {
    try {
      DeviceAndGeoInfo deviceAndGeoInfo = new DeviceAndGeoInfo(
        Boolean.valueOf(headers.getOrDefault("cloudfront-is-mobile-viewer", "false")),
        Boolean.valueOf(headers.getOrDefault("cloudfront-is-tablet-viewer", "false")),
        Boolean.valueOf(headers.getOrDefault("cloudfront-is-smarttv-viewer", "false")),
        Boolean.valueOf(headers.getOrDefault("cloudfront-is-desktop-viewer", "true")),
        Boolean.valueOf(headers.getOrDefault("cloudfront-is-ios-viewer", "false")),
        Boolean.valueOf(headers.getOrDefault("cloudfront-is-android-viewer", "false")),
        headers.get("cloudfront-viewer-country"),
        headers.get("cloudfront-viewer-country-name"),
        headers.get("cloudfront-viewer-country-region"),
        headers.get("cloudfront-viewer-country-region-name"),
        headers.get("cloudfront-viewer-city"),
        headers.get("cloudfront-viewer-postal-code"),
        headers.get("cloudfront-viewer-time-zone"),
        Double.valueOf(headers.getOrDefault("cloudfront-viewer-latitude", "0.0")),
        Double.valueOf(headers.getOrDefault("cloudfront-viewer-longitude", "0.0")),
        headers.get("cloudfront-viewer-address")
      );

      String deviceAndGeoInfoJson = objectMapper.writeValueAsString(deviceAndGeoInfo);
      aidRichInfoRepo.upsertAidRichInfo(aid, deviceAndGeoInfoJson);
    } catch (Exception e) {
      log.error("Can't save device and geo info", e);
      Sentry.captureException(e);
    }
  }

  // TODO
  // 1. Send the same data to s3 via firehose
  // 2. Encoded entity id to be taken care of
  // la -> log activity
  @RequestMapping(value = "/la", method = RequestMethod.POST, produces = MediaType.TEXT_PLAIN_VALUE)
  public String saveActivity(@RequestBody ReqActivityLog activities, @RequestHeader Map<String, String> headers) {
    ArrayList<Activity> activityLog = new ArrayList<>();
    ArrayList<ActivityDt> activityDtLog = new ArrayList<>();

    boolean richInfoAdded = false;
    for (InActivityLog log : activities.getLogs()) {
      ActivityBase activity = getActivityBase(log);

      // demo_opened is the first event that is always fired. During this event we store device and
      // geo information for each aid
      if (!richInfoAdded && StringUtils.equalsIgnoreCase(log.getEvent(), "demo_opened")) {
        updateDeviceAndGeoInformationFromHeader(log.getAid(), headers);
        richInfoAdded = true;
      }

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
