package com.sharefable.api.repo;

import com.sharefable.api.entity.Analytics;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnalyticsRepo extends CrudRepository<Analytics, Long> {
    List<Analytics> findAllByTourId(String tourId);
}
