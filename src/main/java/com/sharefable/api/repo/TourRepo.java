package com.sharefable.api.repo;

import com.sharefable.api.entity.Tour;
import com.sharefable.api.transport.TourDeleted;
import com.sharefable.api.transport.TourWithConfig;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TourRepo extends CrudRepository<Tour, Long> {
  List<Tour> findAllByBelongsToOrgAndDeletedEqualsOrderByUpdatedAtDesc(Long belongsToOrgId, TourDeleted deleted);

  List<Tour> findAllByBelongsToOrgOrderByUpdatedAtDesc(Long belongsToOrgId);

  Optional<Tour> findByRid(String rid);

  Optional<Tour> findByRidAndDeletedEquals(String rid, TourDeleted deleted);

  @Query("SELECT new com.sharefable.api.transport.TourWithConfig(t, e) " +
    "FROM Tour t " +
    "JOIN EntityConfigKV e ON t.belongsToOrg = e.entityId " +
    "WHERE t.rid = :rid AND t.deleted = :deleted")
  Optional<TourWithConfig> findTourWithConfigByRidAndDeleted(String rid, TourDeleted deleted);

  @Query("SELECT new com.sharefable.api.transport.TourWithConfig(t, e) " +
    "FROM Tour t " +
    "JOIN EntityConfigKV e ON t.belongsToOrg = e.entityId " +
    "WHERE t.id = :id")
  Optional<TourWithConfig> findTourWithConfigById(Long id);

  List<Tour> findAllByIdIn(List<Long> id);

  List<Tour> findAllByRidInAndDeletedEquals(List<String> rids, TourDeleted deleted);
}
