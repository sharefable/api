package com.sharefable.api.transport;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Base64Utils;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.Optional;

@Data
@EqualsAndHashCode(callSuper = true)
@Slf4j
public class ParsedReqProxyAsset extends ReqProxyAsset {
    private static final ObjectMapper om = new ObjectMapper();

    private URL originParsed;
    private String cookie;
    private String userAgent;

    private ParsedReqProxyAsset() {
    }

    public static Optional<ParsedReqProxyAsset> from(ReqProxyAsset req) {
        ParsedReqProxyAsset parsedReq = new ParsedReqProxyAsset();
        parsedReq.setOrigin(req.getOrigin());
        parsedReq.setClientInfo(req.getClientInfo());
        try {
            URL originParsed = new URL(req.getOrigin());
            parsedReq.setOriginParsed(originParsed);
        } catch (MalformedURLException e) {
            log.error("Could not parse url because of error {}", e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }

        byte[] bytes = Base64Utils.decodeFromString(req.getClientInfo());
        String clientInfoStr = new String(bytes);
        TypeReference<HashMap<String, String>> typeRef = new TypeReference<>() {
        };
        try {
            HashMap<String, String> map = om.readValue(clientInfoStr, typeRef);
            parsedReq.setCookie(map.get("kie"));
            parsedReq.setUserAgent(map.get("ua"));
        } catch (JsonProcessingException e) {
            log.error("Could not parse clientInfo from body. {}", e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }

        if (parsedReq.cookie == null || parsedReq.userAgent == null) {
            log.error("Either cookie or useragent is null while parsing the proxy asset body");
            return Optional.empty();
        }

        return Optional.of(parsedReq);
    }

    public Optional<ParsedReqProxyAsset> updateUrl(String assetUrl) {
        try {
              URL as = new URL(getOrigin());
              if(!assetUrl.contains("https://")) {
                assetUrl = as.getProtocol()+"://"+as.getHost()+assetUrl;
             }
              URL originParsed = new URL(assetUrl);
              ParsedReqProxyAsset parsedReq = new ParsedReqProxyAsset();
              parsedReq.setOriginParsed(originParsed);
              parsedReq.setCookie(this.getCookie());
              parsedReq.setUserAgent(this.getUserAgent());
              parsedReq.setOrigin(assetUrl);
              parsedReq.setClientInfo(this.getClientInfo());
              return Optional.of(parsedReq);


        } catch (MalformedURLException e) {
            log.error("Could not parse url because of error {}", e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }
}
