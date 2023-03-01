package com.sharefable.api.service;

import com.sharefable.api.common.AssetFilePath;
import com.sharefable.api.common.Utils;
import com.sharefable.api.config.S3Config;
import com.sharefable.api.entity.ProxyAsset;
import com.sharefable.api.repo.ProxyAssetRepo;
import com.sharefable.api.transport.ParsedReqProxyAsset;
import com.sharefable.api.transport.RespProxyAsset;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class ProxyAssetService {
    private final ProxyAssetRepo proxyAssetRepo;
    private final RestTemplate restClient;
    private final S3Service s3Service;
    private final S3Config s3Config;

    @Autowired
    public ProxyAssetService(ProxyAssetRepo proxyAssetRepo, RestTemplate restClient, S3Service s3Service, S3Config s3Config) {
        this.proxyAssetRepo = proxyAssetRepo;
        this.restClient = restClient;
        this.s3Service = s3Service;
        this.s3Config = s3Config;
    }

    @Transactional
    public RespProxyAsset createProxyAsset(ParsedReqProxyAsset body) {
        String origin = body.getOrigin();
        String hashedOrigin = DigestUtils.sha1Hex(origin);
        Optional<ProxyAsset> proxyAsset = proxyAssetRepo.findProxyAssetByRid(hashedOrigin);
        if (proxyAsset.isPresent()) {
            return RespProxyAsset.from(proxyAsset.get(), s3Config);
        }

        HttpHeaders headers = new HttpHeaders();
        if (!StringUtils.isBlank(body.getCookie())) {
            headers.add(HttpHeaders.COOKIE, body.getCookie());
        }
        if (!StringUtils.isBlank(body.getUserAgent())) {
            headers.add(HttpHeaders.USER_AGENT, body.getUserAgent());
        }
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<byte[]> resp = this.restClient.exchange(origin, HttpMethod.GET, entity, byte[].class);
             HttpHeaders nestedRespHeaders = resp.getHeaders();
             String respContentType = nestedRespHeaders.get(HttpHeaders.CONTENT_TYPE).toString();
                int status = resp.getStatusCode().value();
                boolean isValidResponse = status >= 200 && status < 300;
                if (resp.getBody() != null && isValidResponse && respContentType.contains("text/css")) {
                    String fileName = Utils.createUuidWord();
                    // TODO ignore list common css registries like google font
                    //      we would only do nested url resolve for css files
                    //      if content type is gzipped or someother value we have to do decompress the file
                    ArrayList<String> ignoreList = new ArrayList<>();
                    ignoreList.add("fonts.googleapis.com");

                    String respbody = new String(resp.getBody());
                    ArrayList<String> nestedUrls = new ArrayList<>();
                    Pattern urlRegex = Pattern.compile("url\\((.*?)\\)");
                    Matcher urlMatcher = urlRegex.matcher(respbody);

                    while (urlMatcher.find()) {
                        nestedUrls.add(urlMatcher.group(1));
                    }

                    for (String url : nestedUrls) {
                        // TODO resolve relative url
                        boolean flag=false;
                        Optional<ParsedReqProxyAsset> nestedParsedReqBody = body.updateUrl(url);
                        if (nestedParsedReqBody.isEmpty()) continue;
                        for (String mu : ignoreList) {
                            if (url.contains(mu)) {
                                flag = true;
                                break;
                            }
                        }
                        if(flag) {
                            respbody = respbody.replace("url( " + url + ")", "url(" + nestedParsedReqBody.get().getOrigin() + ")");
                        }
                        else {

                                RespProxyAsset nestedProxyUri = createProxyAsset(nestedParsedReqBody.get());
                                log.warn(">>> before {} after {}", url, nestedProxyUri.getProxyUri());
                                if(nestedProxyUri.getProxyUri() == null)
                                {
                                    respbody = respbody.replace("url( " + url + ")", "url(" + nestedParsedReqBody.get().getOrigin() + ")");
                                }
                                else {
                                    respbody = respbody.replace("url( " + url + ")", "url(" + nestedProxyUri.getProxyUri() + ")");
                                }

                            // TODO check if the absolute path return is necessary or relative proxy path is required as we
                            //      already return some proxy information as part of common call


                        }
                    }

                    log.warn("f {} :: origin {} :: cookie {}", fileName, origin, body.getCookie());
                    HttpHeaders respHeaders = resp.getHeaders();
                    // Get the Content-Type information from response and set it directly into the s3 bucket
                    Map<String, String> metadata = new HashMap<>(3);
                    for (Map.Entry<String, List<String>> h : respHeaders.entrySet()) {
                        String headerName = h.getKey();
                        if (StringUtils.equalsIgnoreCase(headerName, HttpHeaders.CONTENT_TYPE)) {
                            // https://stackoverflow.com/a/50405667
                            String contentType = String.join(",", h.getValue());
                            metadata.put(HttpHeaders.CONTENT_TYPE, contentType);
                        } else if (StringUtils.equalsIgnoreCase(headerName, HttpHeaders.CONTENT_ENCODING)) {
                            String contentEncoding = String.join(" ", h.getValue());
                            metadata.put(HttpHeaders.CONTENT_ENCODING, contentEncoding);
                        }
                    }

                    metadata.put("Orig-Url", origin);

                    AssetFilePath assetFilePath = s3Config.getQualifiedPathFor(S3Config.AssetType.ProxyAsset, fileName);
                    assetFilePath = s3Service.upload(assetFilePath, respbody.getBytes(), metadata);

                    ProxyAsset asset = ProxyAsset.builder()
                            .rid(hashedOrigin)
                            .fullOriginUrl(origin)
                            .proxyUri(assetFilePath.getFilePath())
                            .httpStatus(status)
                            .build();

                    ProxyAsset savedAsset = proxyAssetRepo.save(asset);
                    return RespProxyAsset.from(savedAsset, s3Config);


                } else {
                    log.error("Cannot get asset {} . Empty body or not okay status. Status = {}", origin, status);
                    return RespProxyAsset.Empty();
                }

        } catch (HttpStatusCodeException ex) {
            log.error("Cannot get asset {} [Status: {}, resp from server: {}]", origin, ex.getStatusCode(), ex.getResponseBodyAsString());
            ex.printStackTrace();
            return RespProxyAsset.Empty();
        }

    }
}
