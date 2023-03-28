package com.sharefable.api.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sharefable.api.common.AssetFilePath;
import com.sharefable.api.common.Utils;
import com.sharefable.api.config.AppSettings;
import com.sharefable.api.config.S3Config;
import com.sharefable.api.entity.Org;
import com.sharefable.api.entity.User;
import com.sharefable.api.repo.OrgRepo;
import com.sharefable.api.repo.UserRepo;
import com.sharefable.api.transport.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URL;
import java.sql.Timestamp;
import java.util.*;

/*
 * TODO upon implementation of authentication check if the users have access to certain entity
 */

@Service
@Slf4j
public class WorkspaceService extends ServiceBase {
    private final OrgRepo orgRepo;
    private final UserRepo userRepo;
    private final S3Config s3Config;
    private final S3Service s3Service;

    @Autowired
    public WorkspaceService(OrgRepo orgRepo, UserRepo userRepo, S3Service s3Service, S3Config s3Config, AppSettings settings) {
        super(settings, s3Service, s3Config);
        this.orgRepo = orgRepo;
        this.userRepo = userRepo;
        this.s3Config = s3Config;
        this.s3Service = s3Service;
    }

    @Transactional
    public RespOrg newOrg(ReqNewOrg body) {
        String displayName = body.displayName();
        String rid = Utils.createReadableId(displayName);

        Org.OrgBuilder orgBuilder = Org.builder().displayName(displayName).rid(rid);
        if (StringUtils.isNotBlank(body.thumbnail())) {
            Optional<AssetFilePath> assetFilePath = uploadBase64ImageToS3(body.thumbnail(), S3Config.AssetType.Common);
            assetFilePath.ifPresent(filePath -> orgBuilder.thumbnail(filePath.getFilePath()));
        }
        Org org = orgBuilder.build();
        Org savedOrg = orgRepo.save(org);
        return RespOrg.from(savedOrg);
    }

    @Transactional(readOnly = true)
    public RespOrg getOrgByRId(String id) {
        Optional<Org> org = orgRepo.findFirstByRid(id);
        return org.map(RespOrg::from).orElse(RespOrg.Empty());
    }

    @Transactional
    public RespUser newUser(ReqNewUser body) {
        User user = User.builder()
            .firstName(body.firstName())
            .lastName(body.lastName())
            .email(body.email())
            .avatar(body.avatar())
            .belongsToOrg(body.belongsToOrg())
            .build();

        User savedUser = userRepo.save(user);
        return RespUser.from(savedUser);
    }

    @Transactional
    public RespUser getUserEntity(Long id) {
        Optional<User> user = userRepo.findById(id);
        return user.map(RespUser::from).orElse(RespUser.Empty());
    }

    public void getCommonConfig(RespCommonConfig.RespCommonConfigBuilder builder) {
        S3Config.PathConfigForClient pathConfig = s3Config.getPathConfigForClient();
        S3Config.EntityFilesConfig entityFilesConfig = S3Config.getEntityFiles();
        builder
            .commonAssetPath(pathConfig.commonAsset())
            .screenAssetPath(pathConfig.screenAsset())
            .tourAssetPath(pathConfig.tourAsset())
            .dataFileName(entityFilesConfig.dataFile().filename())
            .editFileName(entityFilesConfig.editFile().filename());
    }

    public RespUploadUrl getPreSignedUrlToUploadFile(User user, String contentType, Optional<String> extension) {
        String filename = Utils.createUuidWord();
        if (extension.isPresent()) {
            filename += StringUtils.prependIfMissing(extension.get(), ".");
        }
        AssetFilePath filePath = s3Config.getQualifiedPathFor(
            S3Config.AssetType.UserGenerated, user.getBelongsToOrg().toString(), filename);
        URL url = s3Service.preSignedUrl(filePath, contentType);
        log.warn("content type {} url {}", contentType, url);
        return RespUploadUrl.builder()
            .url(url.toString())
            .expiry("default")
            .filename(filename)
            .build();
    }
    public AuthUser getUserFromJwt(Jwt jwt) throws JsonProcessingException {
        String subject = jwt.getSubject();
        log.warn("~~~ subject {}", subject);
        Map<String, Object> claims = jwt.getClaims();
        Set<Map.Entry<String, Object>> entries = claims.entrySet();
        AuthUser authUser = null;
        for (Map.Entry<String, Object> entry : entries) {
            log.warn("~~~ entry {} :: {}", entry.getKey(), entry.getValue());
            if(Objects.equals(entry.getKey(), "https://identity.sharefable.com/user")) {
                Object value = entry.getValue();
                authUser = convertObjectToAuthUser(value);
                log.warn(">>> json/AuthUesr {} ", authUser);
                break;

            }
        }
        return authUser;
    }

    public AuthUser convertObjectToAuthUser(Object value) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        String json = objectMapper.writeValueAsString(value);

        return objectMapper.readValue(json, AuthUser.class);
    }

    public RespUser createNewUser(Jwt jwt) throws JsonProcessingException {
        log.warn(">>>{}", jwt.getSubject());
        User users = userRepo.findUserByAuthId(jwt.getSubject());
        if( users == null) {
           AuthUser user =  getUserFromJwt(jwt);
            String[] firstname = user.email().split("@");
            log.warn(">>> firstname {} ", firstname);
            User newUser = User.builder()
                    .email(user.email())
                    .avatar(user.picture())
                    .belongsToOrg(1L)
                    .authId(jwt.getSubject())
                    .firstName(firstname[0])
                    .build();
            User createdUser = userRepo.save(newUser);

            return RespUser.from(createdUser);
        }

        Timestamp time = new Timestamp(System.currentTimeMillis());
        userRepo.setUpdatedAt(time,jwt.getSubject());

        return RespUser.from(userRepo.findUserByAuthId(jwt.getSubject()));
    }
}
