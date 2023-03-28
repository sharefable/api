package com.sharefable.api.repo;

import com.sharefable.api.entity.User;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;

@Repository
public interface UserRepo extends CrudRepository<User, Long> {

    @Query(value = "SELECT u from User u where u.authId =?1")
    User findUserByAuthId(String authId);

    User findUserByEmail(String email);

    @Transactional
    @Modifying
    @Query(value = "UPDATE User set updatedAt =:time where authId =:authId")
    void setUpdatedAt(Timestamp time, String authId);
}
