package com.sharefable.api.controller.v1;

import com.sharefable.api.auth.UserPrincipal;
import com.sharefable.api.common.ApiResp;
import com.sharefable.api.config.AppSettings;
import com.sharefable.api.controller.Routes;
import com.sharefable.api.service.WorkspaceService;
import com.sharefable.api.transport.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.Base64Utils;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@RestController
@RequestMapping(Routes.API_V1)
@Slf4j
public class WorkspaceController {
    private final WorkspaceService wsService;
    private final AppSettings settings;

    @Autowired
    public WorkspaceController(WorkspaceService wsService, AppSettings settings) {
        this.wsService = wsService;
        this.settings = settings;
    }

    @RequestMapping(value = Routes.NEW_ORG, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResp<RespOrg> createNewOrg(@RequestBody ReqNewOrg body) {
        ObjectValidationResult validation = body.validate();
        if (!validation.isValid()) {
            return ApiResp.<RespOrg>builder().status(ApiResp.ResponseStatus.Failure).errCode(ApiResp.ErrorCode.IllegalArgs)
                .errStr(String.join("; ", validation.validationMsg())).build();
        }
        body = body.normalizeDisplayName();
        RespOrg org = wsService.newOrg(body);
        return ApiResp.<RespOrg>builder().status(ApiResp.ResponseStatus.Success).data(org).build();
    }

    @RequestMapping(value = Routes.GET_ORG, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResp<RespOrg> getOrg(@RequestParam("rid") Optional<String> rId) {
        if (rId.isEmpty()) {
            return ApiResp.<RespOrg>builder().status(ApiResp.ResponseStatus.Failure).errCode(ApiResp.ErrorCode.IllegalArgs)
                .errStr("Missing parameter").build();
        }
        RespOrg org = wsService.getOrgByRId(rId.get());
        return ApiResp.<RespOrg>builder().status(ApiResp.ResponseStatus.Success).data(org).build();
    }

    @RequestMapping(value = Routes.NEW_USER, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResp<RespUser> newUser(@RequestBody ReqNewUser body) {
        if(body.firstName().equals("") || body.email().equals("")) {
            return ApiResp.<RespUser>builder().status(ApiResp.ResponseStatus.Failure)
                    .errCode(ApiResp.ErrorCode.IllegalArgs)
                    .errStr("First name or email can't be empty").build();
        }
        RespUser user = wsService.newUser(body);
        return ApiResp.<RespUser>builder().status(ApiResp.ResponseStatus.Success).data(user).build();
    }

    @RequestMapping(value = Routes.GET_USER, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResp<RespUser> getUser(@RequestParam Long id) {
        RespUser resp = wsService.getUserEntity(id);
        if(resp.getId() == null) {
            return ApiResp.<RespUser>builder().errCode(ApiResp.ErrorCode.NotFound).errStr("User Not Found").build();
        }
        return ApiResp.<RespUser>builder().status(ApiResp.ResponseStatus.Success).data(resp).build();
    }

    @RequestMapping(value = Routes.GET_COMMON_CONFIG, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResp<RespCommonConfig> getCommonConfig() {
        RespCommonConfig.RespCommonConfigBuilder builder = RespCommonConfig.builder();
        wsService.getCommonConfig(builder);
        builder.latestSchemaVersion(settings.currentSchemaVersion());
        RespCommonConfig resp = builder.build();
        return ApiResp.<RespCommonConfig>builder().status(ApiResp.ResponseStatus.Success).data(resp).build();
    }


    @RequestMapping(value = Routes.UPLOAD_LINK, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResp<RespUploadUrl> getPresignedUrl(
        @RequestParam("te") String contentTypeEncoded,
        @RequestParam("ext") Optional<String> maybeExtension,
        @AuthenticationPrincipal UserPrincipal principal) {
        String contentType = new String(Base64Utils.decodeFromString(contentTypeEncoded), StandardCharsets.UTF_8);
        RespUploadUrl resp = wsService.getPreSignedUrlToUploadFile(principal.userEntity(), contentType, maybeExtension);
        return ApiResp.<RespUploadUrl>builder().status(ApiResp.ResponseStatus.Success).data(resp).build();
    }
}
