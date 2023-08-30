package com.sharefable.api.controller.v1;

import com.sharefable.api.auth.AuthUser;
import com.sharefable.api.common.ApiResp;
import com.sharefable.api.controller.Routes;
import com.sharefable.api.entity.User;
import com.sharefable.api.service.SubscriptionService;
import com.sharefable.api.transport.req.ReqSubscriptionInfo;
import com.sharefable.api.transport.resp.RespSubscription;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(Routes.API_V1)
@Slf4j
@RequiredArgsConstructor
public class SubscriptionController {
    private final SubscriptionService subsService;

    @RequestMapping(value = Routes.CHECKOUT, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResp<RespSubscription> createOrUpdateSubscription(@RequestBody ReqSubscriptionInfo subsInfo, @AuthUser User user) {
        ReqSubscriptionInfo info = subsInfo.normalize();
        RespSubscription subs = subsService.getSubscriptionForUser(user);
        if (subs == null) {
            log.warn("Subscription for user {} has already been created.", user.getEmail());
            subs = subsService.newSubscription(info, user);
        }
        return ApiResp.<RespSubscription>builder().status(ApiResp.ResponseStatus.Success).data(subs).build();
    }

    @RequestMapping(value = Routes.GET_SUBSCRIPTION, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResp<RespSubscription> createOrUpdateSubscription(@AuthUser User user) {
        RespSubscription subs = subsService.getSubscriptionForUser(user);
        return ApiResp.<RespSubscription>builder().status(ApiResp.ResponseStatus.Success).data(subs).build();
    }
}
