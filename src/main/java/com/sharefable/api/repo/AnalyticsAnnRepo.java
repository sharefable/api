package com.sharefable.api.repo;

import com.sharefable.api.entity.AnalyticsAnn;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnalyticsAnnRepo extends CrudRepository<AnalyticsAnn, Long> {
    List<AnalyticsAnn> findAllByTourId(String tourId);
}
