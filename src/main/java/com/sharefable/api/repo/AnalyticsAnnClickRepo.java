package com.sharefable.api.repo;

import com.sharefable.api.entity.AnalyticsAnnClick;
import com.sharefable.api.transport.resp.TourAnnViewsWithPercentile;
import com.sharefable.api.transport.resp.TourAnnWithViews;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnalyticsAnnClickRepo extends CrudRepository<AnalyticsAnnClick, Long> {

    @Query(value = "SELECT NEW com.sharefable.api.transport.resp.TourAnnViews(annClick.annId, SUM(annClick.allViews)) FROM AnalyticsAnnClick annClick WHERE annClick.tourId=:tourId AND annClick.dateYmd > :ymd GROUP BY annClick.annId")
    List<TourAnnWithViews> findTotalViewsForAnn(Long tourId, String ymd);

    List<AnalyticsAnnClick> findByTourId(Long tourId);

    @Query(value = "SELECT NEW com.sharefable.api.transport.resp.TourAnnViewsWithPercentile(annClick.annId, SUM(annClick.allViews), CAST(ROUND(AVG(CAST(SUBSTRING_INDEX(SUBSTRING_INDEX(annClick.timeSpentDist, ',', 6), ',', -1) AS BIGDECIMAL)), 1) AS LONG), CAST(ROUND(AVG(CAST(SUBSTRING_INDEX(SUBSTRING_INDEX(annClick.timeSpentDist, ',', 7), ',', -1) AS BIGDECIMAL)), 1) AS LONG), CAST(ROUND(AVG(CAST(SUBSTRING_INDEX(SUBSTRING_INDEX(annClick.timeSpentDist, ',', 8), ',', -1) AS BIGDECIMAL)), 1) AS LONG), CAST(ROUND(AVG(CAST(SUBSTRING_INDEX(SUBSTRING_INDEX(annClick.timeSpentDist, ',', 9), ',', -1) AS BIGDECIMAL)), 1) AS LONG)) FROM AnalyticsAnnClick annClick WHERE annClick.tourId=:tourId and annClick.dateYmd >:ymd GROUP BY annClick.annId")
    List<TourAnnViewsWithPercentile> findTotalViewWithPercentile(Long tourId, String ymd);
}
