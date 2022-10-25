package com.sharefable.api.controller.v1;

import com.sharefable.api.controller.Routes;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/*
 * Requests could be blocked / unblocked via endpointConfig of an asset, when it's blocked client does not call
 * the resource or proxy the resource, instead this endpoint is called.
 * These endpoints return required status codes that is expected by the client. (304, 301 etc)
 * These endpoints must not make any database / further network call. Also, these endpoints should be outside of auth.
 */

@RestController
@RequestMapping(Routes.API_V1)
@Slf4j
public class CommonRouteController {
    @RequestMapping(
        value = Routes.CMN_REQ_BLOCKED,
        method = { RequestMethod.GET, RequestMethod.POST, RequestMethod.DELETE, RequestMethod.PUT, RequestMethod.PATCH }
    )
    public ResponseEntity<byte[]> blockReq() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(new byte[]{});
    }
}
