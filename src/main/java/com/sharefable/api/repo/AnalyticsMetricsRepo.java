package com.sharefable.api.repo;


import com.sharefable.api.entity.AnalyticsMetrics;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnalyticsMetricsRepo extends CrudRepository<AnalyticsMetrics, Long> {

    @Query(value = "SELECT SUM(metrics.viewsAll) FROM AnalyticsMetrics metrics WHERE metrics.tourId=:tourId AND metrics.dateYmd >= :ymd")
    Long findSumOfAllViewsForTourId(Long tourId, String ymd);

    List<AnalyticsMetrics> findByTourId(Long tourId);
}
