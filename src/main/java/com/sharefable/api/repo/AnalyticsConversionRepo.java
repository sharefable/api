package com.sharefable.api.repo;

import com.sharefable.api.entity.AnalyticsConversion;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnalyticsConversionRepo extends CrudRepository<AnalyticsConversion, Long> {
}
