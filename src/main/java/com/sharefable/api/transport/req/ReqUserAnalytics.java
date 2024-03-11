package com.sharefable.api.transport.req;

import com.sharefable.api.transport.GenerateTSDef;

@GenerateTSDef
public record ReqUserAnalytics(Long tourId, String aid, String data) {
}
