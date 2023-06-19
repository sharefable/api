package com.sharefable.api.controller.v1;

import com.sharefable.api.common.ApiResp;
import com.sharefable.api.controller.Routes;
import com.sharefable.api.service.MediaProcessingInfoService;
import com.sharefable.api.transport.ReqMediaProcess;
import com.sharefable.api.transport.RespMediaProcessingInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(Routes.API_V1)
@Slf4j
public class MediaProcessingController {
    private final MediaProcessingInfoService mpiService;

    @Autowired
    public MediaProcessingController(MediaProcessingInfoService mpiService) {
        this.mpiService = mpiService;
    }

    @RequestMapping(value = Routes.REQ_MEDIA_PROCESSING, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAuthority(@Perm.WRITE_SCREEN)")
    public ApiResp<Object> reqMediaProcessing(@RequestBody ReqMediaProcess body) {
        ReqMediaProcess nBody = body.normalize();
        RespMediaProcessingInfo info = mpiService.sendForProcessing(nBody);
        return ApiResp.builder().status(ApiResp.ResponseStatus.Success).data(info).build();
    }
}
