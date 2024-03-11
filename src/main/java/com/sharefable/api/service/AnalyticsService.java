package com.sharefable.api.service;

import com.sharefable.api.common.AssetFilePath;
import com.sharefable.api.common.SumViews;
import com.sharefable.api.common.Utils;
import com.sharefable.api.config.AppSettings;
import com.sharefable.api.config.S3Config;
import com.sharefable.api.entity.*;
import com.sharefable.api.repo.*;
import com.sharefable.api.transport.*;
import com.sharefable.api.transport.req.ReqUserLevelAnalytics;
import com.sharefable.api.transport.resp.*;
import lombok.extern.slf4j.Slf4j;
import org.javatuples.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Slf4j
public class AnalyticsService extends ServiceBase {
    private final AnalyticsMetricsRepo analyticsMetricsRepo;
    private final AnalyticsAnnClickRepo analyticsAnnClickRepo;
    private final AnalyticsConversionRepo analyticsConversionRepo;
    private final AnalyticsUserAidMappingRepo analyticsUserAidMappingRepo;
    private final TourService tourService;
    private final S3Config s3Config;

    @Autowired
    public AnalyticsService(
        AnalyticsMetricsRepo analyticsMetricsRepo,
        AnalyticsAnnClickRepo analyticsAnnClickRepo,
        AnalyticsConversionRepo analyticsConversionRepo,
        TourService tourService,
        AnalyticsUserAidMappingRepo analyticsUserAidMappingRepo,
        TourRepo tourRepo,
        AppSettings settings,
        S3Service s3Service,
        ScreenRepo screenRepo,
        S3Config s3Config) {
        super(settings, s3Service, s3Config, screenRepo, tourRepo);
        this.analyticsMetricsRepo = analyticsMetricsRepo;
        this.analyticsAnnClickRepo = analyticsAnnClickRepo;
        this.analyticsConversionRepo = analyticsConversionRepo;
        this.analyticsUserAidMappingRepo = analyticsUserAidMappingRepo;
        this.tourService = tourService;
        this.s3Config = s3Config;
    }

    @Transactional(readOnly = true)
    public RespTourView getTotalVisitorsForTour(String rid, Integer days, User user) {
        Tour tour = tourService.getEntityByRIdWithAuthValidation(Tour.class, rid, user);
        List<AnalyticsMetrics> metrics = analyticsMetricsRepo.findByTourId(tour.getId());
        if (metrics.isEmpty()) {
            log.warn("No analytics entry is present for this tour id {} at the time", tour.getId());
            return RespTourView.Empty();
        }
        String dateBeforeCertainDays = Utils.calculateParticularUtcDateFromCurrentUtc(days);
        SumViews sumViews = analyticsMetricsRepo.findSumOfAllVisitorsForTourId(tour.getId(), dateBeforeCertainDays);
        List<TotalVisitorsByYmd> totalVisitorsByYmd = analyticsMetricsRepo.findTotalVisitorsByYmd(tour.getId(), dateBeforeCertainDays);
        return RespTourView.builder()
            .tourId(tour.getId())
            .totalViews(sumViews)
            .totalVisitorsByYmd(totalVisitorsByYmd)
            .build();
    }

    @Transactional(readOnly = true)
    public RespTourAnnViews getAnnViews(String rid, Integer days, User user) {
        Tour tour = tourService.getEntityByRIdWithAuthValidation(Tour.class, rid, user);
        List<AnalyticsAnnClick> annClick = analyticsAnnClickRepo.findByTourId(tour.getId());
        if (annClick.isEmpty()) {
            log.warn("No analytics entry is present for this tour id {} at the time", tour.getId());
            return RespTourAnnViews.Empty();
        }
        String dateBeforeCertainDays = Utils.calculateParticularUtcDateFromCurrentUtc(days);
        List<TourAnnWithViews> tourAnnWithViews = analyticsAnnClickRepo.findTotalViewsForAnn(tour.getId(), dateBeforeCertainDays);
        if (tourAnnWithViews.isEmpty()) {
            return RespTourAnnViews.Empty();
        }
        return RespTourAnnViews.builder()
            .tourId(tour.getId())
            .tourAnnWithViews(tourAnnWithViews)
            .build();

    }

    @Transactional(readOnly = true)
    public RespTourAnnWithPercentile getTimeSpentForEachAnnotation(String rid, Integer days, User user) {
        Tour tour = tourService.getEntityByRIdWithAuthValidation(Tour.class, rid, user);
        List<AnalyticsAnnClick> annClick = analyticsAnnClickRepo.findByTourId(tour.getId());
        if (annClick.isEmpty()) {
            log.warn("No analytics entry is present for this tour id {} at the time", tour.getId());
            return RespTourAnnWithPercentile.Empty();
        }
        String dateBeforeCertainDays = Utils.calculateParticularUtcDateFromCurrentUtc(days);
        List<TourAnnViewsWithPercentile> annInfo = analyticsAnnClickRepo.findTotalViewWithPercentile(tour.getId(), dateBeforeCertainDays);
        if (annInfo.isEmpty()) {
            return RespTourAnnWithPercentile.Empty();
        }
        return RespTourAnnWithPercentile.builder()
            .tourAnnInfo(annInfo)
            .build();
    }

    @Transactional(readOnly = true)
    public RespConversion getTourConversion(String rid, Integer days, User user) {
        Tour tour = tourService.getEntityByRIdWithAuthValidation(Tour.class, rid, user);
        List<AnalyticsConversion> tourConversion = analyticsConversionRepo.findByTourId(tour.getId());
        if (tourConversion.isEmpty()) {
            log.warn("No analytics entry is present for this tour id {} at the time", tour.getId());
            return RespConversion.Empty();
        }
        String dateBeforeCertainDays = Utils.calculateParticularUtcDateFromCurrentUtc(days);
        List<ButtonClicks> buttonInfo = analyticsConversionRepo.findClicksForAllButtonIdInATour(tour.getId(), dateBeforeCertainDays);
        if (buttonInfo.isEmpty()) {
            return RespConversion.Empty();
        }
        return RespConversion.builder()
            .tourId(tour.getId())
            .buttonsWithTotalClicks(buttonInfo)
            .build();
    }

    @Transactional(readOnly = true)
    public RespTourUsers getUsersLevelAnalytics(String rid, Integer days, User user) {
        Tour tour = tourService.getEntityByRIdWithAuthValidation(Tour.class, rid, user);
        List<AnalyticsUserAidMapping> analyticsUserAidMapping = analyticsUserAidMappingRepo.findByTourId(tour.getId());
        if (analyticsUserAidMapping.isEmpty()) {
            log.warn("No analytics entry is present for this tour id {} at the time", tour.getId());
            return RespTourUsers.Empty();
        }
        String dateBeforeCertainDays = Utils.calculateParticularUtcDateFromCurrentUtc(days);
        List<TourUsers> allTourUsers = analyticsUserAidMappingRepo.findUsersByYmd(tour.getId(), dateBeforeCertainDays);
        Long uniqueEmails = analyticsUserAidMappingRepo.findUniqueEmails(tour.getId(), dateBeforeCertainDays);
        if (allTourUsers.isEmpty()) {
            log.warn("No analytics entry is present for this tour id {} at the time", tour.getId());
            return RespTourUsers.Empty();
        }
        return RespTourUsers.builder()
            .UniqueEmailCount(uniqueEmails)
            .tourUsers(allTourUsers)
            .build();
    }

    public RespUserLevelAnalyticsUrl uploadUserLevelAnalyticsToS3(ReqUserLevelAnalytics body) {
        try {
            Pair<String, String> userLevelAnalyticsPath = getUserLevelAnalyticsPath(body.tourId(), body.aid());
            String prefix = userLevelAnalyticsPath.getValue0();
            String s3UriToFile = userLevelAnalyticsPath.getValue1();
            uploadDataFileToS3(
                body.data(),
                prefix,
                S3Config.getEntityFiles().userLevelAnalytics(),
                S3Config.AssetType.Analytics);

            return RespUserLevelAnalyticsUrl.builder()
                .analyticsUrl(s3UriToFile)
                .build();
        } catch (Exception e) {
            log.error("Error while trying to upload analytics of an user to s3. Message: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong");
        }
    }

    public RespUserLevelAnalyticsUrl getUploadUserAnalyticsUrl(String rid, String aid, User user) {
        Tour tour = tourService.getEntityByRIdWithAuthValidation(Tour.class, rid, user);
        try {
            Pair<String, String> userLevelAnalyticsPath = getUserLevelAnalyticsPath(tour.getId(), aid);
            String s3UriToFile = userLevelAnalyticsPath.getValue1();
            return RespUserLevelAnalyticsUrl.builder()
                .analyticsUrl(s3UriToFile)
                .build();
        } catch (Exception e) {
            log.error("Error while trying to get the user analytics s3 uri for tour rid{}. Message: {}", rid, e.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong");
        }
    }

    protected Pair<String, String> getUserLevelAnalyticsPath(Long tourId, String aid) {
        String prefixHash = tourId + "/" + aid;
        AssetFilePath qualifiedPathFor = s3Config.getQualifiedPathFor(
            S3Config.AssetType.Analytics, prefixHash, S3Config.getEntityFiles().userLevelAnalytics().filename());
        return Pair.with(prefixHash, qualifiedPathFor.getS3UriToFile());
    }

}
