package com.sharefable.api.controller.v1.vendor;

import com.sharefable.api.controller.Routes;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping(Routes.API_V1)
@Slf4j
@RequiredArgsConstructor
public class EmbedlyController {


  @RequestMapping(value = Routes.EMBEDLY_EMBED, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  public Map<String, Object> getToken(
    @RequestParam("url") String url,
    @RequestParam("format") String format,
    @RequestParam("maxwidth") Optional<Integer> maxWidth,
    @RequestParam("maxheight") Optional<Integer> maxHeight
  ) {
    if (!StringUtils.equalsIgnoreCase(format, "json"))
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "format must be json");


    URL pUrl;
    String decodedUrl;
    try {
      decodedUrl = URLDecoder.decode(url, StandardCharsets.UTF_8);
      pUrl = new URL(decodedUrl);
    } catch (MalformedURLException e) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, url + " is not valid URL");
    }

    int width = maxWidth.orElse(1066);
    int height = maxHeight.orElse(600);

    String[] pathArr = StringUtils.split(pUrl.getPath(), "/");
    String demoId = pathArr[pathArr.length - 1];
    String html = String.format("""
         <iframe
         src="https://app.sharefable.com/embed/demo/%s"
         height="%d"
         width="%d"
         style="border: 1px solid rgba(0, 0, 0, 0.1);"
       />
      """, demoId, height, width);

    return Map.of(
      "version", "1.0",
      "type", "rich",
      "height", height,
      "width", width,
      "provider_name", "Fable",
      "provider_url", "https://sharefable.com/",
      "url", decodedUrl,
      "html", html
    );
  }
}
