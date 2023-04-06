package com.sharefable.api.service;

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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URL;
import java.util.Optional;

@Service
@Slf4j
public class WorkspaceService extends ServiceBase {
    private final OrgRepo orgRepo;
    private final S3Config s3Config;
    private final UserRepo userRepo;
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
    public RespOrg newOrg(ReqNewOrg body, User user) throws Exception {
        String displayName = body.displayName();
        String rid = Utils.createReadableId(displayName);
        String emailDomain = Utils.getDomainFromEmail(user.getEmail());
        Optional<Org> mayBeOrg = orgRepo.findOrgByDomain(emailDomain);
        if (mayBeOrg.isEmpty()) {
            Org.OrgBuilder orgBuilder = Org.builder().displayName(displayName).domain(emailDomain).rid(rid);
            if (StringUtils.isNotBlank(body.thumbnail())) {
                Optional<AssetFilePath> assetFilePath = uploadBase64ImageToS3(body.thumbnail(), S3Config.AssetType.Common);
                assetFilePath.ifPresent(filePath -> orgBuilder.thumbnail(filePath.getFilePath()));
            }
            Org org = orgBuilder.build();
            Org savedOrg = orgRepo.save(org);
            user.setBelongsToOrg(savedOrg.getId());
            userRepo.save(user);
            return RespOrg.from(savedOrg);
        }
        return RespOrg.Empty();
    }

    @Transactional
    public RespUser updateUserFirstAndLastName(ReqNewUser body, User user) {
        user.setFirstName(body.firstName());
        user.setLastName(body.lastName());
        User savedUser = userRepo.save(user);
        return RespUser.from(savedUser);
    }

    @Transactional(readOnly = true)
    public RespOrg getOrgByRId(String id) {
        Optional<Org> org = orgRepo.findFirstByRid(id);
        return org.map(RespOrg::from).orElse(RespOrg.Empty());
    }

    @Transactional(readOnly = true)
    public RespOrg getOrgByEmail(String email) throws Exception {
        String emailDomain = Utils.getDomainFromEmail(email);
        Optional<Org> org = orgRepo.findOrgByDomain(emailDomain);
        return org.map(RespOrg::from).orElse(RespOrg.Empty());
    }

    @Transactional
    public RespOrg setOrgForUser(User user) throws Exception {
        String emailDomain = Utils.getDomainFromEmail(user.getEmail());
        Optional<Org> org = orgRepo.findOrgByDomain(emailDomain);
        user.setBelongsToOrg(org.get().getId());
        userRepo.save(user);
        return RespOrg.from(org.get());
    }

    @Transactional(readOnly = true)
    public RespUser respUserBasedOnOrganization(User user) throws Exception {
        RespUser respUser = RespUser.from(user);
        boolean isUserPartOfAnOrg = user.getBelongsToOrg() != null;
        respUser.setPartOfOrg(isUserPartOfAnOrg);
        if (!isUserPartOfAnOrg) {
            // If user is not part of an org then find out is there implicit org that is present as part of user's
            // email domain
            Optional<Org> mayBeOrg = orgRepo.findOrgByDomain(Utils.getDomainFromEmail(user.getEmail()));
            respUser.setImplicitOrgFoundForUser(mayBeOrg.isPresent());
        } else {
            respUser.setImplicitOrgFoundForUser(true);
        }
        return respUser;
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

}
