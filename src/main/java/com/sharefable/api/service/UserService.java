package com.sharefable.api.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sharefable.api.entity.User;
import com.sharefable.api.repo.UserRepo;
import com.sharefable.api.transport.AuthUser;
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

    public User getOrCreateUserFromJwt(Jwt jwt) throws JsonProcessingException {
        Map<String, Object> claims = jwt.getClaims();
        Set<Map.Entry<String, Object>> entries = claims.entrySet();
        AuthUser authUser = null;
        for (Map.Entry<String, Object> entry : entries) {
           // log.warn("~~~ entry {} :: {}", entry.getKey(), entry.getValue());
            Object claimKey = entry.getKey();
            if(claimKey.equals("https://identity.sharefable.com/user")) {
                Object userInfo = entry.getValue();
                authUser = convertObjectToAuthUser(userInfo);
                break;
            }
        }
        assert authUser != null;
        User user = this.userRepo.findUserByEmail(authUser.email());
        if(user == null) {
            return createNewUserIfNotExist(authUser,jwt.getSubject());
        }
        return user;
    }

    public User createNewUserIfNotExist(AuthUser user, String authId) {
            String[] firstname = user.email().split("@");
            User newUser = User.builder()
                    .email(user.email())
                    .avatar(user.picture())
                    .belongsToOrg(1L)
                    .authId(authId)
                    .firstName(firstname[0])
                    .build();
            return userRepo.save(newUser);
    }

    public AuthUser convertObjectToAuthUser(Object value) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        String json = objectMapper.writeValueAsString(value);
        return objectMapper.readValue(json, AuthUser.class);
    }
}
