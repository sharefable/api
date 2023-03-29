package com.sharefable.api.repo;

import com.sharefable.api.entity.User;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepo extends CrudRepository<User, Long> {
    Optional<User> findUserByEmail(String email);

    @Modifying
    @Query("UPDATE User SET belongsToOrg = :id WHERE id = :userId")
    void updateUserOrg(Long id,Long userId);
}
