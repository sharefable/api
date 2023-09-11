package com.sharefable.api.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sharefable.api.service.UserService;
import io.sentry.protocol.User;
import io.sentry.spring.jakarta.SentryUserProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class SentryUserInfoConfig implements SentryUserProvider {

    private final UserService userService;

    private Map<String, String> otherUserDetails = new HashMap<>();

    public SentryUserInfoConfig(UserService userService) {
        this.userService = userService;
    }

    public User provideUser() {
        User sentryUser = new User();
        if (SecurityContextHolder.getContext().getAuthentication().getPrincipal() instanceof Jwt) {
            Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            try {
                com.sharefable.api.entity.User fableUser = userService.getOrCreateUserFromJwt(jwt);
                otherUserDetails.put("orgId", fableUser.getBelongsToOrg().toString());
                otherUserDetails.put("Active", fableUser.getActive().toString());
                sentryUser.setEmail(fableUser.getEmail());
                sentryUser.setUsername(fableUser.getFirstName() + fableUser.getLastName());
                sentryUser.setData(otherUserDetails);
                return sentryUser;
            } catch (JsonProcessingException e) {
                log.warn("Error while setting sentry user");
            }
        }
        return null;
    }
}
