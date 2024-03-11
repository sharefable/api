package com.sharefable.api.controller.v1;

import com.sharefable.api.auth.AuthUser;
import com.sharefable.api.common.ApiResp;
import com.sharefable.api.controller.Routes;
import com.sharefable.api.entity.User;
import com.sharefable.api.service.AnalyticsService;
import com.sharefable.api.transport.req.ReqUserLevelAnalytics;
import com.sharefable.api.transport.resp.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(Routes.API_V1)
@RequiredArgsConstructor
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    @RequestMapping(value = Routes.TOTAL_VIEWS, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAuthority(@Perm.VIEW_ANALYTICS)")
    public ApiResp<RespTourView> getTotalViews(@RequestParam(name = "rid") String rid, @RequestParam(name = "d") Integer days, @AuthUser User user) {
        RespTourView resp = analyticsService.getTotalVisitorsForTour(rid, days, user);
        return ApiResp.<RespTourView>builder().status(ApiResp.ResponseStatus.Success).data(resp).build();
    }

    @RequestMapping(value = Routes.ANN_VIEWS, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAuthority(@Perm.VIEW_ANALYTICS)")
    public ApiResp<RespTourAnnViews> getAnnViewInfo(@RequestParam(name = "rid") String rid, @RequestParam(name = "d") Integer days, @AuthUser User user) {
        RespTourAnnViews resp = analyticsService.getAnnViews(rid, days, user);
        return ApiResp.<RespTourAnnViews>builder().status(ApiResp.ResponseStatus.Success).data(resp).build();
    }

    @RequestMapping(value = Routes.STEPS_DURATION, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAuthority(@Perm.VIEW_ANALYTICS)")
    public ApiResp<RespTourAnnWithPercentile> getStepsVisited(@RequestParam(name = "rid") String rid, @RequestParam(name = "d") Integer days, @AuthUser User user) {
        RespTourAnnWithPercentile resp = analyticsService.getTimeSpentForEachAnnotation(rid, days, user);
        return ApiResp.<RespTourAnnWithPercentile>builder().status(ApiResp.ResponseStatus.Success).data(resp).build();
    }

    @RequestMapping(value = Routes.CONVERSION, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAuthority(@Perm.VIEW_ANALYTICS)")
    public ApiResp<RespConversion> getConversion(@RequestParam(name = "rid") String rid, @RequestParam(name = "d") Integer days, @AuthUser User user) {
        RespConversion resp = analyticsService.getTourConversion(rid, days, user);
        return ApiResp.<RespConversion>builder().status(ApiResp.ResponseStatus.Success).data(resp).build();
    }

    @RequestMapping(value = Routes.GET_ALL_TOUR_USERS, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAuthority(@Perm.VIEW_ANALYTICS)")
    public ApiResp<RespTourUsers> getUsersLevelAnalytics(@RequestParam(name = "rid") String rid, @RequestParam(name = "d") Integer days, @AuthUser User user) {
        RespTourUsers resp = analyticsService.getUsersLevelAnalytics(rid, days, user);
        return ApiResp.<RespTourUsers>builder().status(ApiResp.ResponseStatus.Success).data(resp).build();
    }

    @RequestMapping(value = Routes.UPLOAD_USER_LEVEL_ANALYTICS, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAuthority(@Perm.VIEW_ANALYTICS)")
    public ApiResp<RespUserLevelAnalyticsUrl> uploadUserLevelAnalytics(@RequestBody ReqUserLevelAnalytics body) {
        RespUserLevelAnalyticsUrl resp = analyticsService.uploadUserLevelAnalyticsToS3(body);
        return ApiResp.<RespUserLevelAnalyticsUrl>builder().status(ApiResp.ResponseStatus.Success).data(resp).build();
    }

    @RequestMapping(value = Routes.GET_UPLOAD_USER_LEVEL_ANALYTICS_URL, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAuthority(@Perm.VIEW_ANALYTICS)")
    public ApiResp<RespUserLevelAnalyticsUrl> getUserLevelAnalyticsUrl(@RequestParam(name = "rid") String rid, @RequestParam(name = "aid") String aid, @AuthUser User user) {
        RespUserLevelAnalyticsUrl resp = analyticsService.getUploadUserAnalyticsUrl(rid, aid, user);
        return ApiResp.<RespUserLevelAnalyticsUrl>builder().status(ApiResp.ResponseStatus.Success).data(resp).build();
    }
}
