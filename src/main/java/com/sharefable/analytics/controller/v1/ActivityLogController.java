package com.sharefable.analytics.controller.v1;

import com.sharefable.Routes;
import com.sharefable.analytics.entity.Activity;
import com.sharefable.analytics.repo.ActivityRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(Routes.API_V1)
public class ActivityLogController {

  @Autowired
  private ActivityRepo activityRepo;

  @RequestMapping(value = "/la", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
  public Activity saveActivity(@RequestBody ReqActivityLog activity) {
    Activity activityEntity = Activity.builder()
      .eventTime(activity.getEventTime())
      .encEntityId(activity.getEncEntityId())
      .event(activity.getEvent())
      .aid(activity.getAid())
      .sid(activity.getSid())
      .clockOffset(activity.getClockOffset())
      .tz(activity.getTz())
      .payload(activity.getPayload())
      .build();

    return activityRepo.save(activityEntity);
  }
}
