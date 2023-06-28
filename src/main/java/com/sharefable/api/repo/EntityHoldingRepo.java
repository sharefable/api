package com.sharefable.api.repo;

import com.sharefable.api.entity.EntityHolding;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface EntityHoldingRepo extends CrudRepository<EntityHolding, Long> {
    Optional<EntityHolding> findEntityHoldingByEntityKey(Long tourId);
}
