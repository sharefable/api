package com.sharefable.api.controller.v1;

import com.sharefable.api.common.ApiResp;
import com.sharefable.api.controller.Routes;
import com.sharefable.api.service.AnalyticsAnnService;
import com.sharefable.api.service.AnalyticsService;
import com.sharefable.api.transport.resp.RespAnalytics;
import com.sharefable.api.transport.resp.RespAnalyticsAnn;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(Routes.API_V1)
@RequiredArgsConstructor
public class AnalyticsController {
    private final AnalyticsService analyticsService;
    private final AnalyticsAnnService analyticsAnnService;

    @RequestMapping(value = Routes.NO_OF_VIEWS, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResp<RespAnalytics> getNoOfViews(
            @RequestParam(name = "tourId", defaultValue = "") String tourId,
            @RequestParam(name = "days", defaultValue = "30") String days
    ) {

        if (tourId == null || tourId.isEmpty()) {
            RespAnalytics resp = new RespAnalytics();
            resp.setErrorMessage("Tour ID is required");

            return ApiResp.<RespAnalytics>builder()
                    .status(ApiResp.ResponseStatus.Failure)
                    .data(resp)
                    .build();
        }

        RespAnalytics resp = analyticsService.getNoOfViewsByTourId(tourId);

        return ApiResp.<RespAnalytics>builder()
                .status(ApiResp.ResponseStatus.Success)
                .data(resp)
                .build();
    }

    @RequestMapping(value = Routes.ANN_VIEW_INFO, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResp<RespAnalyticsAnn> getAnnViewInfo(
            @RequestParam(name = "tourId", defaultValue = "") String tourId,
            @RequestParam(name = "days", defaultValue = "30") String days
    ) {

        if (tourId == null || tourId.isEmpty()) {
            RespAnalyticsAnn resp = new RespAnalyticsAnn();
            resp.setErrorMessage("Tour ID is required");

            return ApiResp.<RespAnalyticsAnn>builder()
                    .status(ApiResp.ResponseStatus.Failure)
                    .data(RespAnalyticsAnn.Empty())
                    .build();
        }

        RespAnalyticsAnn resp = analyticsAnnService.getAnnDataByTourId(tourId);

        return ApiResp.<RespAnalyticsAnn>builder()
                .status(ApiResp.ResponseStatus.Success)
                .data(resp)
                .build();
    }
}
