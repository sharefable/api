package com.sharefable.api.transport.req;

import com.sharefable.api.transport.GenerateTSDef;
import com.sharefable.api.transport.NfHookUserInfo;
import com.sharefable.api.transport.SlackEvents;

@GenerateTSDef
public record ReqNfHook(SlackEvents eventName, NfHookUserInfo payload) {
}
