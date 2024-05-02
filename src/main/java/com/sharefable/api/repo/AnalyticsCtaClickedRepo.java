package com.sharefable.api.repo;

import com.sharefable.api.entity.AnalyticsCtaClicked;
import com.sharefable.api.transport.CtaMappedWithUrl;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

@Repository
public interface AnalyticsCtaClickedRepo extends CrudRepository<AnalyticsCtaClicked, Long> {

  @Query(value = "SELECT NEW com.sharefable.api.transport.CtaMappedWithUrl(ctaClicked.url, COUNT(*)) FROM AnalyticsCtaClicked ctaClicked WHERE ctaClicked.tourId IN :tourIds AND ctaClicked.updatedAt > :ymd GROUP BY ctaClicked.url")
  List<CtaMappedWithUrl> findCtaClickedCountByTourIdsMappingWithUrl(List<Long> tourIds, Timestamp ymd);

  @Query(value = "SELECT COUNT(*) FROM AnalyticsCtaClicked ctaClicked WHERE ctaClicked.tourId IN :tourIds AND ctaClicked.updatedAt > :ymd")
  Long findCtaClickedCountByTourIds(List<Long> tourIds, Timestamp ymd);
}