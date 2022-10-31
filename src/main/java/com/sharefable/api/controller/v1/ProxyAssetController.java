package com.sharefable.api.controller.v1;


import co.elastic.clients.elasticsearch.nodes.Http;
import com.sharefable.api.common.ApiResp;
import com.sharefable.api.common.Utils;
import com.sharefable.api.common.req.NewProxyAssetReqBody;
import com.sharefable.api.common.req.NewProxyAssetReqBodyParsed;
import com.sharefable.api.common.req.QueryProxyAssetReqBody;
import com.sharefable.api.common.req.ReqParamMissingException;
import com.sharefable.api.common.resp.ProxyAssetMappingResp;
import com.sharefable.api.controller.Routes;
import com.sharefable.api.entity.AssetMapping;
import com.sharefable.api.service.ProjectAssetService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.UriUtils;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping(Routes.API_V1)
@Slf4j
public class ProxyAssetController {
    private final ProjectAssetService projectAssetService;

    @Autowired
    public ProxyAssetController(ProjectAssetService projectAssetService) {
        this.projectAssetService = projectAssetService;
    }

    @RequestMapping(
        value = Routes.NEW_ASSET,
        method = RequestMethod.POST,
        produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResp createOrUpdateProxyAssetMapping(
        @PathVariable("id") Long projectId,
        @RequestBody NewProxyAssetReqBody body) throws ReqParamMissingException, MalformedURLException {
        log.info("{} is called with projectId {} and body {}", Routes.NEW_ASSET, projectId, body);

        NewProxyAssetReqBodyParsed parsedBody = NewProxyAssetReqBodyParsed.from(body);
        AssetMapping assetMapping = projectAssetService.createAssetMapping(projectId, parsedBody);
        if (assetMapping == null) {
            return ApiResp.builder()
                .status(ApiResp.ResponseStatus.Failure)
                .errStr("Can't create mapping")
                .errCode(ApiResp.ErrorCode.NotFound).build();
        }
        return ApiResp.builder().status(ApiResp.ResponseStatus.Success).data("ok").build();
    }

    @RequestMapping(
        value = Routes.GET_ALL_PROXY_MAPPING,
        method = {RequestMethod.GET}
    )
    public ApiResp getAllProxyMappingForProject(@PathVariable("id") Long projectId) {
        log.info("{} is called with projectId {}", Routes.GET_ALL_PROXY_MAPPING, projectId);
        List<AssetMapping> proxyMap = projectAssetService.getProxyMap(projectId);
        return ApiResp.builder()
            .status(ApiResp.ResponseStatus.Success)
            .data(proxyMap)
            .build();
    }


    @RequestMapping(
        value = Routes.GET_ASSET_MAPPING_BY_ID,
        method = {RequestMethod.GET}
    )
    public ApiResp getAssetMappingById(
        @PathVariable("projectId") Long projectId,
        @PathVariable("assetId") Long assetId) {
        log.info("Asset mapping request for id {}", assetId);

        AssetMapping asset = projectAssetService.getAssetById(assetId, projectId);
        if (asset == null) {
            log.error("Asset mapping {} requested but not found", assetId);
            return ApiResp.builder()
                .status(ApiResp.ResponseStatus.Failure)
                .errCode(ApiResp.ErrorCode.NotFound)
                .errStr("Asset not found")
                .build();
        }
        if (!Objects.equals(asset.getProjectId(), projectId)) {
            log.error("Asset mapping {} found but not part of project {}", assetId, projectId);
            return ApiResp.builder()
                .status(ApiResp.ResponseStatus.Failure)
                .errCode(ApiResp.ErrorCode.NotFound)
                .errStr("Asset not found")
                .build();
        }
        return ApiResp.builder()
            .status(ApiResp.ResponseStatus.Success)
            .data(asset)
            .build();
    }

    @RequestMapping(
        value = Routes.GET_PROXY_ASSET_BY_ID,
        method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.DELETE, RequestMethod.PUT, RequestMethod.PATCH}
    )
    public ResponseEntity<byte[]> getProxyAssetById(
        @PathVariable("projectId") Long projectId,
        @PathVariable("assetId") Long assetId,
        HttpServletRequest req) {
        log.info("Asset request by id uri: {}, method: {}", req.getRequestURI(), req.getMethod());

        AssetMapping asset = projectAssetService.getAssetById(assetId, projectId);
        if (asset == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new byte[]{});
        }

        try {
            Map<String, String> reqParams = null;
            String rawQueryStr = req.getQueryString();
            if (rawQueryStr != null && !rawQueryStr.trim().equalsIgnoreCase("")) {
                reqParams = UriComponentsBuilder
                    .fromUri(new URI("https://stash.sharefable.com?" + rawQueryStr))
                    .build()
                    .getQueryParams()
                    .toSingleValueMap();

                Utils.decodeQueryParamsInPlace(reqParams);
            }
            String reqBody = req.getReader().lines().collect(Collectors.joining(System.lineSeparator()));
            QueryProxyAssetReqBody body = QueryProxyAssetReqBody.builder()
                .method(HttpMethod.resolve(req.getMethod()))
                .queryParams(reqParams)
                .reqBody(reqBody.trim().equalsIgnoreCase("") ? null : reqBody)
                .build();

            ProxyAssetMappingResp mapping = projectAssetService.getAssetByName(asset, body);

            if (!mapping.isFound()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new byte[]{});
            }

            String contentType = mapping.getProxy().getContentType();
            HttpHeaders headers = new HttpHeaders();
            if (contentType != null && !contentType.equals("")) {
                headers.add("Content-Type", contentType);
            }

            return ResponseEntity.status(mapping.getProxy().getStatus())
                .headers(headers)
                .body(mapping.getBody());
        } catch (URISyntaxException | IOException e) {
            log.error("Could not form url for searching. Error: {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }
}
