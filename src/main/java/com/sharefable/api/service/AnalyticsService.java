package com.sharefable.api.service;

import com.sharefable.api.common.Utils;
import com.sharefable.api.entity.*;
import com.sharefable.api.repo.AnalyticsAnnClickRepo;
import com.sharefable.api.repo.AnalyticsConversionRepo;
import com.sharefable.api.repo.AnalyticsMetricsRepo;
import com.sharefable.api.repo.TourRepo;
import com.sharefable.api.transport.ButtonClicks;
import com.sharefable.api.transport.TourAnnViewsWithPercentile;
import com.sharefable.api.transport.TourAnnWithViews;
import com.sharefable.api.transport.resp.RespConversion;
import com.sharefable.api.transport.resp.RespTourAnnViews;
import com.sharefable.api.transport.resp.RespTourAnnWithPercentile;
import com.sharefable.api.transport.resp.RespTourView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@Slf4j
public class AnalyticsService {
    private final AnalyticsMetricsRepo analyticsMetricsRepo;
    private final AnalyticsAnnClickRepo analyticsAnnClickRepo;
    private final AnalyticsConversionRepo analyticsConversionRepo;
    private final TourRepo tourRepo;

    @Autowired
    public AnalyticsService(AnalyticsMetricsRepo analyticsMetricsRepo, AnalyticsAnnClickRepo analyticsAnnClickRepo, AnalyticsConversionRepo analyticsConversionRepo, TourRepo tourRepo) {
        this.analyticsMetricsRepo = analyticsMetricsRepo;
        this.analyticsAnnClickRepo = analyticsAnnClickRepo;
        this.analyticsConversionRepo = analyticsConversionRepo;
        this.tourRepo = tourRepo;
    }

    @Transactional(readOnly = true)
    public RespTourView getTotalViewsForTour(Long tourId, Integer days, User user) {
        validateTourBelongsToUser(user, tourId);
        List<AnalyticsMetrics> maybeMetrics = analyticsMetricsRepo.findByTourId(tourId);

        if (maybeMetrics.isEmpty()) {
            log.warn("No analytics entry is present for this tour id {} at the time", tourId);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No analytics entry is present for this tour id {} at the time");
        }
        String dateBeforeCertainDays = Utils.calculateParticularUtcDateFromCurrentUtc(days);
        Long totalViews = analyticsMetricsRepo.findSumOfAllViewsForTourId(tourId, dateBeforeCertainDays);
        if (totalViews == null) {
            return RespTourView.Empty();
        }
        return RespTourView.builder()
            .tourId(tourId)
            .totalViews(totalViews)
            .build();
    }

    @Transactional(readOnly = true)
    public RespTourAnnViews getAnnViews(Long tourId, Integer days, User user) {
        validateTourBelongsToUser(user, tourId);
        List<AnalyticsAnnClick> maybeAnnClick = analyticsAnnClickRepo.findByTourId(tourId);
        if (maybeAnnClick.isEmpty()) {
            log.warn("No analytics entry is present for this tour id {} at the time", tourId);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No analytics entry is present for this tour id [" + tourId + "] at the time");
        }
        String dateBeforeCertainDays = Utils.calculateParticularUtcDateFromCurrentUtc(days);
        List<TourAnnWithViews> tourAnnWithViews = analyticsAnnClickRepo.findTotalViewsForAnn(tourId, dateBeforeCertainDays);
        if (tourAnnWithViews.isEmpty()) {
            return RespTourAnnViews.Empty();
        }
        return RespTourAnnViews.builder()
            .tourId(tourId)
            .tourAnnWithViews(tourAnnWithViews)
            .build();

    }

    @Transactional(readOnly = true)
    public RespTourAnnWithPercentile getStepsVisited(Long tourId, Integer days, User user) {
        validateTourBelongsToUser(user, tourId);
        List<AnalyticsAnnClick> maybeAnnClick = analyticsAnnClickRepo.findByTourId(tourId);
        if (maybeAnnClick.isEmpty()) {
            log.warn("No analytics entry is present for this tour id {} at the time", tourId);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No analytics entry present for this tour at the time");
        }
        String dateBeforeCertainDays = Utils.calculateParticularUtcDateFromCurrentUtc(days);
        List<TourAnnViewsWithPercentile> annInfo = analyticsAnnClickRepo.findTotalViewWithPercentile(tourId, dateBeforeCertainDays);
        if (annInfo.isEmpty()) {
            return RespTourAnnWithPercentile.Empty();
        }
        return RespTourAnnWithPercentile.builder()
            .tourAnnInfo(annInfo)
            .build();
    }

    @Transactional(readOnly = true)
    public RespConversion getTourConversion(Long tourId, Integer days, User user) {
//        validateTourBelongsToUser(user, tourId);
        List<AnalyticsConversion> maybeAnnConversion = analyticsConversionRepo.findByTourId(tourId);
        if (maybeAnnConversion.isEmpty()) {
            log.warn("No analytics entry is present for this tour id {} at the time", tourId);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No analytics entry present for this tour at the time");
        }
        String dateBeforeCertainDays = Utils.calculateParticularUtcDateFromCurrentUtc(days);
        List<ButtonClicks> buttonInfo = analyticsConversionRepo.findClicksForAllButtonIdInATour(tourId, dateBeforeCertainDays);
        if (buttonInfo.isEmpty()) {
            return RespConversion.Empty();
        }
        return RespConversion.builder()
            .tourId(tourId)
            .buttonsWithTotalClicks(buttonInfo)
            .build();
    }

    private void validateTourBelongsToUser(User user, Long tourId) {
        Optional<Tour> maybeTour = tourRepo.findById(tourId);
        if (maybeTour.isPresent()) {
            if (!Objects.equals(user.getBelongsToOrg(), maybeTour.get().getBelongsToOrg())) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User does not have access to this tour: " + tourId + ", as the user doesn't belong to the org");
            }
        }
        log.warn("Tour for tour id {} is not present", tourId);
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tour for tour id [" + tourId + "] not present");
    }
}
