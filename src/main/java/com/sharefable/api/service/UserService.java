package com.sharefable.api.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sharefable.api.entity.User;
import com.sharefable.api.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@Qualifier("userService")
@RequiredArgsConstructor
public class UserService {
    private final UserRepo userRepo;
    ObjectMapper objectMapper = new ObjectMapper();

    public User getOrCreateUserFromJwt(Jwt jwt) throws JsonProcessingException {
        Map<String, Object> claims = jwt.getClaims();
        String userDetailsClaim = claims.get("https://identity.sharefable.com/user").toString();
        UserClaimFromAuth0 userClaimFromAuth0 = objectMapper.readValue(userDetailsClaim, UserClaimFromAuth0.class);
        Optional<User> maybeUser = this.userRepo.findUserByEmail(userClaimFromAuth0.email());
        return maybeUser.orElse(createNewUserIfNotExist(userClaimFromAuth0, jwt.getSubject()));
    }

    public User createNewUserIfNotExist(UserClaimFromAuth0 user, String authId) {
        User newUser = User.builder()
            .email(user.email())
            .avatar(user.picture())
            .belongsToOrg(1L)
            .authId(authId)
            .firstName(user.givenName)
            .lastName(user.familyName)
            .build();
        return userRepo.save(newUser);
    }

    record UserClaimFromAuth0(String picture, String email, String familyName, String givenName) {
    }
}
