package com.sharefable.api.controller.v1.vendor;

import com.sharefable.api.config.AppSettings;
import com.sharefable.api.config.vendor.HubspotConfig;
import com.sharefable.api.controller.Routes;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping(Routes.API_V1)
@Slf4j
@RequiredArgsConstructor
public class HubspotController {
  private final AppSettings appSettings;
  private final HubspotConfig hubspotConfig;

  private boolean isValidHubspotRequest(String signature, HttpServletRequest request) {
    String webhookUrl = appSettings.getPublicEndpoint() + request.getRequestURI() + "?" + request.getQueryString();
    String text = DigestUtils.sha256Hex(StringUtils.join(List.of(
      hubspotConfig.getClientSecret(),
      request.getMethod(),
      webhookUrl
    ), ""));
    boolean isValid = StringUtils.equals(text, signature);
    if (!isValid) {
      log.error("Hubspot request not valid method=[{}] webhook=[{}] gen_txt=[{}] sig=[{}]",
        request.getMethod(),
        webhookUrl,
        text,
        signature);
    }

    return isValid;
  }

  @RequestMapping(value = Routes.HUBSPOT_DATA_FETCH_URL_HOOK, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  public Lead360Data getLead360Data(
    @RequestParam(name = "associatedObjectId") String hsLeadId,
    @RequestHeader("X-HubSpot-Signature") String hsSig,
    HttpServletRequest request
  ) {
    if (!isValidHubspotRequest(hsSig, request)) {
      throw new ResponseStatusException(HttpStatusCode.valueOf(401), "Not verified");
    }

    System.out.println(appSettings.getPublicEndpoint());
    System.out.println(hsLeadId);
    System.out.println(hsSig);
    System.out.println(request.getRequestURI());
    System.out.println(request.getPathInfo());
    System.out.println(request.getQueryString());
//    System.out.println(body); // 5283919377


//    Prop prop = new Prop("12");
    LeadResult result1 = new LeadResult(
      1235L,
      "Hubspot demo",
      "https://app.sharefable.com",
      12,
      "No",
      1711045915271L,
      120,
      "https://app.sharefable.com/link2"
    );

    LeadResult result2 = new LeadResult(
      1236L,
      "ABM Campaign 1",
      "https://app.sharefable.com",
      85,
      "Yes",
      1711045915271L,
      300,
      "https://app.sharefable.com/link"
    );

    return new Lead360Data(new LeadResult[]{result1, result2});
  }

  public record Lead360Data(
    LeadResult[] results
  ) {
  }

  public record LeadResult(
    Long objectId,
    String title,
    String link,
    Integer completionPercentage,
    String ctaClicked,
    Long lastSeenAt,
    Integer timeSpent,
    String activityLink
  ) {
  }
}
