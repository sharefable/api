package com.sharefable.api.service;

import com.sharefable.api.config.AppSettings;
import com.sharefable.api.config.S3Config;
import com.sharefable.api.entity.AnalyticsAnn;
import com.sharefable.api.repo.AnalyticsAnnRepo;
import com.sharefable.api.repo.ScreenRepo;
import com.sharefable.api.repo.TourRepo;
import com.sharefable.api.transport.resp.RespAnalyticsAnn;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class AnalyticsAnnService extends ServiceBase {
    private final AnalyticsAnnRepo analyticsAnnRepo;
    private ScreenService screenService;
    private S3Config s3Config;
    private TourRepo tourRepo;

    @Autowired
    public AnalyticsAnnService(AnalyticsAnnRepo analyticsAnnRepo, TourRepo tourRepo, AppSettings settings, S3Service s3Service, S3Config s3Config, ScreenRepo screenRepo, ScreenService screenService) {
        super(settings, s3Service, s3Config, screenRepo, tourRepo);
        this.analyticsAnnRepo = analyticsAnnRepo;
    }

    @Transactional(readOnly = true)
    public RespAnalyticsAnn getAnnDataByTourId(String tourId) {

        List<AnalyticsAnn> analytics = analyticsAnnRepo.findAllByTourId(tourId);

        RespAnalyticsAnn respAnalyticsAnn = RespAnalyticsAnn.builder().build();
        return respAnalyticsAnn;
    }

}
