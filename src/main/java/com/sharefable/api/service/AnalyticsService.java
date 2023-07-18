package com.sharefable.api.service;

import com.sharefable.api.config.AppSettings;
import com.sharefable.api.config.S3Config;
import com.sharefable.api.entity.Analytics;
import com.sharefable.api.repo.AnalyticsRepo;
import com.sharefable.api.repo.ScreenRepo;
import com.sharefable.api.repo.TourRepo;
import com.sharefable.api.transport.resp.RespAnalytics;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class AnalyticsService extends ServiceBase {
    private final AnalyticsRepo analyticsRepo;
    private ScreenService screenService;
    private S3Config s3Config;
    private TourRepo tourRepo;


    @Autowired
    public AnalyticsService(AnalyticsRepo analyticsRepo, TourRepo tourRepo, AppSettings settings, S3Service s3Service, S3Config s3Config, ScreenRepo screenRepo, ScreenService screenService) {
        super(settings, s3Service, s3Config, screenRepo, tourRepo);
        this.analyticsRepo = analyticsRepo;
    }

    @Transactional(readOnly = true)
    public RespAnalytics getNoOfViewsByTourId(String tourId) {

        List<Analytics> analytics = analyticsRepo.findAllByTourId(tourId);

        long sumOfViews = analytics.stream()
                .mapToLong(Analytics::getAllViews)
                .sum();

        return RespAnalytics.builder().noOfViews(sumOfViews).build();
    }
}
