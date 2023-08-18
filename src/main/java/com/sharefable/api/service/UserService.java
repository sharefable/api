package com.sharefable.api.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sharefable.api.common.ExcludeEmailDomain;
import com.sharefable.api.common.Utils;
import com.sharefable.api.entity.User;
import com.sharefable.api.repo.UserRepo;
import com.sharefable.api.transport.JobType;
import com.sharefable.api.transport.NotifySlackJobInfo;
import com.sharefable.api.transport.resp.RespOrg;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@Qualifier("userService")
@RequiredArgsConstructor
public class UserService {
    private final UserRepo userRepo;
    private final WorkspaceService workspaceService;
    private final MediaProcessingService mediaProcessingService;

    ObjectMapper objectMapper = new ObjectMapper();

    // used from AuthUser annotation
    public User getOrCreateUserFromJwt(Jwt jwt) throws JsonProcessingException {
        Map<String, Object> claims = jwt.getClaims();
        Object userDetailsClaim = claims.get("https://identity.sharefable.com/user");
        String userDetailsClaimStr = objectMapper.writeValueAsString(userDetailsClaim);
        UserClaimFromAuth0 userClaimFromAuth0 = objectMapper.readValue(userDetailsClaimStr, UserClaimFromAuth0.class);
        Optional<User> maybeUser = this.userRepo.findUserByEmail(userClaimFromAuth0.email());
        return maybeUser.orElseGet(() -> createNewUserIfNotExist(userClaimFromAuth0, jwt.getSubject()));
    }

    public User createNewUserIfNotExist(UserClaimFromAuth0 user, String authId) {
        String emailDomain = Utils.getDomainFromEmail(user.email());
        if (StringUtils.isBlank(emailDomain)) {
            log.error("Can't find domain from email {}", user.email());
            throw new IllegalStateException("Can't create user");
        }
        User newUser = User.builder()
                .email(user.email())
                .avatar(user.picture())
                .authId(authId)
                .firstName(StringUtils.substring(user.givenName, 0, 49))
                .lastName(StringUtils.substring(user.familyName, 0, 49))
                .domainBlacklisted(ExcludeEmailDomain.NOT_ALLOWED.contains(emailDomain))
                .build();
        sendNotificationToSlack(user.email());
        return userRepo.save(newUser);
    }

    private void sendNotificationToSlack(String userEmail) {
        List<RespOrg> org = workspaceService.getOrgByEmail(userEmail);
        String keyPath = UUID.randomUUID().toString();
        NotifySlackJobInfo notifySlackJobInfo = NotifySlackJobInfo.builder()
                .key(keyPath)
                .eventName("NEW_USER_SIGNUP")
                .emailId(userEmail)
                .build();

        if (org.isEmpty()) {
            notifySlackJobInfo.setOrgStatus("created_the_org");
        } else {
            notifySlackJobInfo.setOrgStatus("joined_the_org");
        }
        mediaProcessingService.submitJob(keyPath, JobType.NF, notifySlackJobInfo);
    }

    record UserClaimFromAuth0(String picture, String email, String familyName, String givenName) {
    }
}
