package com.sharefable.api.service.vendor;

import com.sharefable.api.config.vendor.CobaltConfig;
import com.sharefable.api.entity.Tour;
import com.sharefable.api.entity.User;
import com.sharefable.api.repo.TourRepo;
import com.sharefable.api.transport.req.ReqCobaltEvent;
import com.sharefable.api.transport.resp.RespAccountToken;
import com.sharefable.api.transport.resp.RespLinkedApps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.DefaultUriBuilderFactory;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@Slf4j
public class CobaltService {
  private final CobaltConfig cobaltConfig;
  private final TourRepo tourRepo;
  private final RestTemplate restClient;

  @Autowired
  public CobaltService(CobaltConfig cobaltConfig, TourRepo tourRepo, RestTemplate restClient) {
    this.cobaltConfig = cobaltConfig;
    this.tourRepo = tourRepo;
    this.restClient = restClient;

    DefaultUriBuilderFactory defaultUriBuilderFactory = new DefaultUriBuilderFactory();
    defaultUriBuilderFactory.setEncodingMode(DefaultUriBuilderFactory.EncodingMode.NONE);
    this.restClient.setUriTemplateHandler(defaultUriBuilderFactory);
  }

  public RespAccountToken getTokenForLinkedAccount(User user) {
    try {
      HttpHeaders headers = getCommonHeaders();
      ReqToken reqToken = new ReqToken(user.getBelongsToOrg().toString());
      HttpEntity<ReqToken> entity = new HttpEntity<>(reqToken, headers);
      ResponseEntity<RespAccountToken> resp = this.restClient.exchange(cobaltConfig.getTokenUrl(), HttpMethod.POST, entity, RespAccountToken.class);
      return resp.getBody();
    } catch (Exception e) {
      log.error("#getTokenForLinkedAccount", e);
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong");
    }
  }

  public List<RespLinkedApps> getAllApplicationForLinkedAccount(User user) {
    try {
      HttpHeaders headers = getCommonHeaders();
      headers.set(CobaltConfig.LINKED_ACCOUNT_ID, user.getBelongsToOrg().toString());
      HttpEntity<Void> entity = new HttpEntity<>(headers);
      ResponseEntity<RespLinkedApps[]> resp = this.restClient.exchange(cobaltConfig.getListAppUrl(), HttpMethod.GET, entity, RespLinkedApps[].class);
      return Arrays.asList(Objects.requireNonNull(resp.getBody()));
    } catch (Exception e) {
      log.error("#getAllApplicationForLinkedAccount", e);
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong while getting list of application for the linked account");
    }
  }

  public void sendUserEvents(ReqCobaltEvent event, String tourRid) {
    Optional<Tour> maybeTour = tourRepo.findByRid(tourRid);
    if (maybeTour.isEmpty()) return;

    try {
      senEventsToCobalt(event, maybeTour.get().getBelongsToOrg().toString());
    } catch (Exception e) {
      log.error("#sendUserEvents", e);
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong while sending event");
    }
  }

  public void sendEventToSetApplicationProperties(ReqCobaltEvent event, User user) {
    try {
      senEventsToCobalt(event, user.getBelongsToOrg().toString());
    } catch (Exception e) {
      log.error("#sendEventToCobaltToSetApplicationProperties", e);
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong while sending event");
    }
  }

  public void senEventsToCobalt(ReqCobaltEvent event, String accountId) {
    HttpHeaders headers = getCommonHeaders();
    headers.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
    headers.set(CobaltConfig.LINKED_ACCOUNT_ID, accountId);
    HttpEntity<ReqCobaltEvent> entity = new HttpEntity<>(event, headers);
    this.restClient.exchange(cobaltConfig.getAppEventUrl(), HttpMethod.POST, entity, String.class);
  }

  private HttpHeaders getCommonHeaders() {
    HttpHeaders headers = new HttpHeaders();
    headers.set(CobaltConfig.API_KEY, cobaltConfig.getApiKey());
    return headers;
  }

  public record ReqToken(String linked_account_id) {
  }
}
