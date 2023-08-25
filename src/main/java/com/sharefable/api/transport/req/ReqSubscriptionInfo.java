package com.sharefable.api.transport.req;

import com.sharefable.api.transport.GenerateTSDef;
import com.sharefable.api.transport.SubscriptionType;

@GenerateTSDef
public record ReqSubscriptionInfo(
    SubscriptionType type
) {
}
