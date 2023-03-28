package com.sharefable.api.service;

import com.sharefable.api.entity.User;
import com.sharefable.api.repo.UserRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@Qualifier("userService")
public class UserService {
    private final UserRepo userRepo;

    @Autowired
    public UserService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    public User getUser(Jwt jwt) {
        return this.userRepo.findUserByAuthId(jwt.getSubject());
    }
}
