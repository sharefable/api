package com.sharefable.api.service;

import com.sharefable.api.entity.User;
import com.sharefable.api.repo.UserRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@Qualifier("userService")
public class UserService {
    private final UserRepo userRepo;

    @Autowired
    public UserService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    public User getUserFromJwt(Jwt jwt) {
        String subject = jwt.getSubject();
        log.warn("~~~ subject {}", subject);
        Map<String, Object> claims = jwt.getClaims();
        Set<Map.Entry<String, Object>> entries = claims.entrySet();
        for (Map.Entry<String, Object> entry : entries) {
            log.warn("~~~ entry {} :: {}", entry.getKey(), entry.getValue());
        }
        return this.userRepo.findUserByEmail(subject);
    }
}
