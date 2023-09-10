package com.sharefable.api.config;

import io.sentry.protocol.User;
import io.sentry.spring.jakarta.SentryUserProvider;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class SentryUserInfoConfig implements SentryUserProvider {

    public User provideUser() {
        User sentryUser = new User();
        if (SecurityContextHolder.getContext().getAuthentication().getPrincipal() instanceof Jwt) {
            Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            Map<String, Object> claims = jwt.getClaims();
            for (Map.Entry<String, Object> entry : claims.entrySet()) {
                if (entry.getKey().equals("https://identity.sharefable.com/user")) {
                    Map<String, Object> value = (Map<String, Object>) entry.getValue();
                    sentryUser.setEmail(value.get("email").toString());
                    sentryUser.setName(value.get("givenName").toString());
                    return sentryUser;
                }
            }
        }
        return null;
    }
}
