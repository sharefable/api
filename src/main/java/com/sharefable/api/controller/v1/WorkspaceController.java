package com.sharefable.api.controller.v1;

import com.sharefable.api.auth.AuthUser;
import com.sharefable.api.common.ApiResp;
import com.sharefable.api.config.AppSettings;
import com.sharefable.api.controller.Routes;
import com.sharefable.api.entity.User;
import com.sharefable.api.service.WorkspaceService;
import com.sharefable.api.transport.RespCommonConfig;
import com.sharefable.api.transport.RespUploadUrl;
import com.sharefable.api.transport.RespUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.Base64Utils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@RestController
@RequestMapping(Routes.API_V1)
@Slf4j
@RequiredArgsConstructor
public class WorkspaceController {
    private final WorkspaceService wsService;
    private final AppSettings settings;

//    @RequestMapping(value = Routes.NEW_ORG, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ApiResp<RespOrg> createNewOrg(@RequestBody ReqNewOrg body, @AuthUser User user) throws Exception {
//        ObjectValidationResult validation = body.validate();
//        if (!validation.isValid()) {
//            return ApiResp.<RespOrg>builder().status(ApiResp.ResponseStatus.Failure).errCode(ApiResp.ErrorCode.IllegalArgs)
//                .errStr(String.join("; ", validation.validationMsg())).build();
//        }
//        body = body.normalizeDisplayName();
//        RespOrg org = wsService.newOrg(body, user);
//        if (org.getRid() == null) {
//            return ApiResp.<RespOrg>builder().status(ApiResp.ResponseStatus.Failure).errCode(ApiResp.ErrorCode.IllegalArgs)
//                .errStr("Organisation already present").build();
//        }
//        return ApiResp.<RespOrg>builder().status(ApiResp.ResponseStatus.Success).data(org).build();
//    }

//    @RequestMapping(value = Routes.GET_ORG, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ApiResp<RespOrg> getOrgForUser(@AuthUser User user) throws Exception {
//        RespOrg org = wsService.getOrgByEmail(user.getEmail());
//        if (org.getRid() == null) {
//            return ApiResp.<RespOrg>builder().status(ApiResp.ResponseStatus.Failure).errCode(ApiResp.ErrorCode.NotFound)
//                .errStr("Org not found").build();
//        }
//        return ApiResp.<RespOrg>builder().status(ApiResp.ResponseStatus.Success).data(org).build();
//    }

//    @RequestMapping(value = Routes.SET_USER_ORG, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ApiResp<RespOrg> assignDefaultOrgForUserUsingDomain(@AuthUser User user) throws Exception {
//        RespOrg org = wsService.setOrgForUser(user);
//        return ApiResp.<RespOrg>builder().status(ApiResp.ResponseStatus.Success).data(org).build();
//    }

    @RequestMapping(value = Routes.IAM, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResp<RespUser> newUser(@AuthUser User user) throws Exception {
        RespUser respUser = wsService.respUserBasedOnOrganization(user);
        return ApiResp.<RespUser>builder().status(ApiResp.ResponseStatus.Success).data(respUser).build();
    }

//    @RequestMapping(value = Routes.UPDATE_USER, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ApiResp<RespUser> updateUserName(@RequestBody ReqNewUser body, @AuthUser User user) {
//
//        RespUser respUser = wsService.updateUserFirstAndLastName(body, user);
//        return ApiResp.<RespUser>builder().status(ApiResp.ResponseStatus.Success).data(respUser).build();
//    }

    @RequestMapping(value = Routes.GET_COMMON_CONFIG, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResp<RespCommonConfig> getCommonConfig() {
        RespCommonConfig.RespCommonConfigBuilder builder = RespCommonConfig.builder();
        wsService.getCommonConfig(builder);
        builder.latestSchemaVersion(settings.currentSchemaVersion());
        RespCommonConfig resp = builder.build();
        return ApiResp.<RespCommonConfig>builder().status(ApiResp.ResponseStatus.Success).data(resp).build();
    }


    @PreAuthorize("hasAuthority(@Perm.WRITE_TOUR)")
    @RequestMapping(value = Routes.UPLOAD_LINK, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResp<RespUploadUrl> getPresignedUrl(
        @RequestParam("te") String contentTypeEncoded,
        @RequestParam("ext") Optional<String> maybeExtension,
        @AuthUser User user) {
        String contentType = new String(Base64Utils.decodeFromString(contentTypeEncoded), StandardCharsets.UTF_8);
        RespUploadUrl resp = wsService.getPreSignedUrlToUploadFile(user, contentType, maybeExtension);
        return ApiResp.<RespUploadUrl>builder().status(ApiResp.ResponseStatus.Success).data(resp).build();
    }
}
