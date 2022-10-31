package com.sharefable.api.common.req;

import com.sharefable.api.common.Utils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.*;
import java.util.HashMap;
import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Data
@EqualsAndHashCode(callSuper = true)
@Slf4j
public class NewProxyAssetReqBodyParsed extends NewProxyAssetReqBody {
    private MediaType contentType;
    private HttpStatus status;
    private URL sourcePage;
    private URL url;
    private Map<String, String> queryParams;
    private Map<String, Object> meta;
    // An asset / resource is marked root if it's the html page for the origin (namely index.html)
    private boolean isRoot = false;
    // Flag to indicate if a request url host is different from origin url host then
    // Like if the url to resource is fonts.googleapis.com/css2 but originated from localhost:8080/usage
    // then this is false, otherwise true
    private boolean isSameOrigin = false;
    private String urlOrigin = "";

    public static final String FALLBACK_MEDIA_TYPE = "fable/fallback-mime";

    public static NewProxyAssetReqBodyParsed from(NewProxyAssetReqBody rawBody) throws MalformedURLException {
        NewProxyAssetReqBodyParsed parsedBody = new NewProxyAssetReqBodyParsed();

        rawBody.setUrlNotParsed(rawBody.getUrlNotParsed().trim());

        parsedBody.setMethod(rawBody.getMethod());
        parsedBody.setReqBody(rawBody.getReqBody());
        parsedBody.setRespBody(rawBody.getRespBody());
        parsedBody.setSourcePage(new URL(rawBody.getSourcePageNotParsed()));
        parsedBody.setUrl(new URL(rawBody.getUrlNotParsed()));
        parsedBody.setReqHeaders(rawBody.getReqHeaders());
        parsedBody.setRespHeaders(rawBody.getRespHeaders());
        parsedBody.setSameOrigin(Utils.isSameOrigin(parsedBody.url, parsedBody.sourcePage));
        parsedBody.setUrlOrigin(Utils.getOriginStr(parsedBody.url));

        int statusRaw = rawBody.getStatusNotParsed();
        // We would ideally not send 304 while serving a request
        // https://developer.mozilla.org/en-US/docs/Web/HTTP/Status/304
        statusRaw = statusRaw == 304 ? 200 : statusRaw;
        HttpStatus status = HttpStatus.resolve(statusRaw);
        parsedBody.setStatus(status);
        parsedBody.setRoot(Utils.isSameUrl(parsedBody.url, parsedBody.sourcePage));

        MediaType parsedMediaType;
        try {
           parsedMediaType = MediaType.parseMediaType(rawBody.getContentTypeNotParsed());
        } catch (Exception ex) {
            log.error("MediaType {} could not be parsed, error {}", rawBody.getContentTypeNotParsed(), ex.getMessage());
            parsedMediaType = MediaType.parseMediaType(FALLBACK_MEDIA_TYPE);
        }
        parsedBody.setContentType(parsedMediaType);

        try {
            // Parse query parameter and url decode the values
            // With encoded value the ES matching of tokens becomes inaccurate
            Map<String, String> queryParams =
                UriComponentsBuilder.fromUri(parsedBody.getUrl().toURI()).build().getQueryParams().toSingleValueMap();
            Utils.decodeQueryParamsInPlace(queryParams);
            parsedBody.setQueryParams(queryParams);
        } catch (URISyntaxException e) {
            log.error("Error while extracting query parameters from proxy url link. Msg: {}", e.getMessage());
            parsedBody.setQueryParams(new HashMap<>());
        }

        Map<String, Object> meta = new HashMap<>();
        meta.put("origUrl", rawBody.getUrlNotParsed());
        if (parsedBody.isRoot()) {
            // For html pages we add additional content from the url so that when client is requesting the html
            // it can use those url components if necessary
            try {
                URI uri = new URI(rawBody.getUrlNotParsed());
                meta.put("urlPath", uri.getPath());
                String f = uri.getFragment();
                String q = uri.getRawQuery();
                if (f == null && q == null) {
                    meta.put("f", "");
                } else if (f == null) {
                    meta.put("f", "?" + q);
                } else {
                    meta.put("f", "#" + f);
                }
            } catch (URISyntaxException e) {
                e.printStackTrace();
                log.warn("Couldn't set additional meta property for *.html page with url {}", rawBody.getUrlNotParsed());
            }

        }
        parsedBody.setMeta(meta);

        return parsedBody;
    }
}
