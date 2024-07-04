package com.sharefable.api.transport.req;

import com.sharefable.api.common.EntityInfo;
import com.sharefable.api.transport.GenerateTSDef;
import com.sharefable.api.transport.Responsiveness;
import com.sharefable.api.transport.TourSettings;

import java.util.Map;
import java.util.Optional;

@GenerateTSDef
public record ReqEntityPropUpdate(
  String rid,
  Optional<Map<String, Object>> site,
  Optional<Boolean> inProgress,
  Optional<Boolean> responsive,
  Optional<Responsiveness> responsive2,
  Optional<TourSettings> settings,
  Optional<EntityInfo> info
) {
}
