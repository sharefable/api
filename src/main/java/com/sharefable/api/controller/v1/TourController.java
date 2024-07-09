package com.sharefable.api.controller.v1;

import com.sharefable.api.auth.AuthUser;
import com.sharefable.api.common.ApiResp;
import com.sharefable.api.common.TopLevelEntityType;
import com.sharefable.api.config.AppSettings;
import com.sharefable.api.controller.Routes;
import com.sharefable.api.entity.ApiKey;
import com.sharefable.api.entity.User;
import com.sharefable.api.service.EntityService;
import com.sharefable.api.service.WorkspaceService;
import com.sharefable.api.transport.EditTour;
import com.sharefable.api.transport.OnboardingTourForPrev;
import com.sharefable.api.transport.TourDeleted;
import com.sharefable.api.transport.req.*;
import com.sharefable.api.transport.resp.RespCommonConfig;
import com.sharefable.api.transport.resp.RespDemoEntity;
import com.sharefable.api.transport.resp.RespDemoEntityWithSubEntities;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping(Routes.API_V1)
@Slf4j
@RequiredArgsConstructor
public class TourController {
  private final EntityService tourService;
  private final WorkspaceController wsController;
  private final WorkspaceService wsService;
  private final AppSettings appSettings;

  @RequestMapping(value = Routes.GET_ALL_TOURS, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  //@PreAuthorize("hasAuthority(@Perm.READ_TOUR)")
  public ApiResp<RespDemoEntity[]> getAllTours(@AuthUser User user) {
    Long orgId = user.getBelongsToOrg();
    List<RespDemoEntity> allTours = tourService.getAllEntityForOrg(orgId, TourDeleted.ACTIVE, TopLevelEntityType.TOUR);
    return ApiResp.<RespDemoEntity[]>builder().status(ApiResp.ResponseStatus.Success).data(allTours.toArray(RespDemoEntity[]::new)).build();
  }

  @RequestMapping(value = Routes.NEW_TOUR, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
  //@PreAuthorize("hasAuthority(@Perm.WRITE_TOUR)")
  public ApiResp<RespDemoEntity> newTour(@RequestBody ReqNewTour body, @AuthUser User user) {
    ReqNewTour req = body.normalizeDisplayName();
    RespDemoEntity tour = tourService.createNewEntity(req, user, TopLevelEntityType.TOUR);
    return ApiResp.<RespDemoEntity>builder().status(ApiResp.ResponseStatus.Success).data(tour).build();
  }

  @RequestMapping(value = Routes.GET_TOUR, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<RespDemoEntity> getTourByRId(@RequestParam("rid") String rId, @RequestParam("s") Optional<Boolean> shouldGetScreens, @RequestParam("_i") Optional<Boolean> shouldGetDeleted) {
    RespDemoEntity tour = tourService.getEntityByRid(rId, shouldGetScreens.orElse(Boolean.FALSE), shouldGetDeleted.orElse(Boolean.FALSE), TopLevelEntityType.TOUR);
    return ApiResp.<RespDemoEntity>builder().data(tour).build();
  }

  @RequestMapping(value = Routes.GET_TOUR_BY_ID, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<RespDemoEntity> getTourById(@PathVariable("id") Long id) {
    RespDemoEntity resp = tourService.getTourById(id);
    return ApiResp.<RespDemoEntity>builder().data(resp).build();
  }

  @RequestMapping(value = Routes.RECORD_TOUR_EDIT, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
  //@PreAuthorize("hasAuthority(@Perm.WRITE_TOUR)")
  public ApiResp<RespDemoEntity> recordEdit(@RequestBody ReqRecordEdit body, @AuthUser User user) {
    RespDemoEntity resp = tourService.updateEditForTour(body, user, EditTour.INDEX);
    return ApiResp.<RespDemoEntity>builder().data(resp).build();
  }

  @RequestMapping(value = Routes.RECORD_TOUR_LOADER_EDIT, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
  //@PreAuthorize("hasAuthority(@Perm.WRITE_TOUR)")
  public ApiResp<RespDemoEntity> recordLoaderEdit(@RequestBody ReqRecordEdit body, @AuthUser User user) {
    RespDemoEntity resp = tourService.updateEditForTour(body, user, EditTour.LOADER);
    return ApiResp.<RespDemoEntity>builder().data(resp).build();
  }

  @RequestMapping(value = Routes.RENAME_TOUR, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
  //@PreAuthorize("hasAuthority(@Perm.WRITE_TOUR)")
  public ApiResp<RespDemoEntity> renameTour(@RequestBody ReqRenameGeneric body, @AuthUser User user) {
    ReqRenameGeneric nBody = body.normalizeDisplayName();
    RespDemoEntity resp = tourService.renameEntity(nBody, user, TopLevelEntityType.TOUR);
    return ApiResp.<RespDemoEntity>builder().data(resp).build();
  }

  @RequestMapping(value = Routes.DUPLICATE_TOUR, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
  //@PreAuthorize("hasAuthority(@Perm.WRITE_TOUR)")
  @Transactional
  public ApiResp<RespDemoEntityWithSubEntities> duplicateTour(@RequestBody ReqDuplicateTour body, @AuthUser User user) {
    ReqDuplicateTour nBody = body.normalizeDisplayName();
    RespDemoEntityWithSubEntities resp = tourService.duplicateTour(nBody, user);
    return ApiResp.<RespDemoEntityWithSubEntities>builder().data(resp).build();
  }

  @RequestMapping(value = Routes.DELETE_TOUR, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
  //@PreAuthorize("hasAuthority(@Perm.WRITE_TOUR)")
  public ApiResp<RespDemoEntity[]> deleteTour(@RequestBody ReqEntityRid body, @AuthUser User user) {
    List<RespDemoEntity> allTours = tourService.removeEntity(body, user, TopLevelEntityType.TOUR);
    return ApiResp.<RespDemoEntity[]>builder().status(ApiResp.ResponseStatus.Success).data(allTours.toArray(RespDemoEntity[]::new)).build();
  }

  @RequestMapping(value = Routes.PUBLISH_TOUR, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<RespDemoEntity> publishTour(@RequestBody ReqEntityRid body, @AuthUser User user) {
    RespCommonConfig commonConfig = wsController.getCommonConfig().getData();
    RespDemoEntity resp = tourService.publishTour(body, user, commonConfig);
    return ApiResp.<RespDemoEntity>builder().status(ApiResp.ResponseStatus.Success).data(resp).build();
  }

  @RequestMapping(value = Routes.PUBLISH_TOUR_INTERNAL, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<RespDemoEntity> publishTour(@RequestBody ReqEntityRid body) {
    if (!appSettings.isMigrationFlatSet()) {
      log.error("Migration requested but flag not set.");
      throw new ResponseStatusException(HttpStatusCode.valueOf(404));
    }
    RespCommonConfig commonConfig = wsController.getCommonConfig().getData();
    RespDemoEntity resp = tourService.publishTour(body, commonConfig);
    return ApiResp.<RespDemoEntity>builder().status(ApiResp.ResponseStatus.Success).data(resp).build();
  }

  @RequestMapping(value = Routes.ONBOARDING_TOUR, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<RespDemoEntityWithSubEntities[]> getOnboardingTours(@AuthUser User user) {
    List<RespDemoEntityWithSubEntities> allOnboardingTours = tourService.createOnboardingTourInUserAccount(user);
    return ApiResp.<RespDemoEntityWithSubEntities[]>builder().status(ApiResp.ResponseStatus.Success).data(allOnboardingTours.toArray(RespDemoEntityWithSubEntities[]::new)).build();
  }

  @RequestMapping(value = Routes.ONBOARDING_TOUR_PREVIEW_ONLY, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<List<OnboardingTourForPrev>> getOnboardingToursForPreview(@AuthUser User user) {
    List<OnboardingTourForPrev> tourForPreview = tourService.getOnboardingToursForPreview(user);
    return ApiResp.<List<OnboardingTourForPrev>>builder().status(ApiResp.ResponseStatus.Success).data(tourForPreview).build();
  }

  @RequestMapping(value = Routes.UPDATE_TOUR_PROPERTY, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<RespDemoEntity> updateTourProperty(@RequestBody ReqEntityPropUpdate body, @AuthUser User user) {
    RespDemoEntity respDemoEntity = tourService.updateEntityProperty(body, user, TopLevelEntityType.TOUR);
    return ApiResp.<RespDemoEntity>builder().status(ApiResp.ResponseStatus.Success).data(respDemoEntity).build();
  }

  @RequestMapping(value = Routes.GET_TOUR_ASSET_FILE_PATH, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<String> getTourAssetPath(@RequestParam("id") Long tourId) {
    String assetPath = tourService.getAssetPathForTour(tourId);
    return ApiResp.<String>builder().status(ApiResp.ResponseStatus.Success).data(assetPath).build();
  }

  @RequestMapping(value = Routes.GET_ALL_TOURS_BY_API_KEY, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<List<RespDemoEntity>> getAllTours(@RequestHeader(name = "X-API-KEY") String apiKey) {
    ApiKey key = wsService.getApiKey(apiKey);
    log.info("GET_ALL_TOURS_API_KEY api key {}", apiKey);
    if (key == null) {
      log.error("Can't find api key {}", apiKey);
      throw new ResponseStatusException(HttpStatusCode.valueOf(404));
    }
    List<RespDemoEntity> allTours = tourService.getAllEntityForOrg(key.getOrg().getId(), TourDeleted.ACTIVE, TopLevelEntityType.TOUR);
    log.info("GET_ALL_TOURS_API_KEY  orgId {} len {}", key.getOrg().getId(), allTours.size());
    return ApiResp.<List<RespDemoEntity>>builder().status(ApiResp.ResponseStatus.Success).data(allTours).build();
  }

  @RequestMapping(value = Routes.COPY_TOUR_TO_DIFFERENT_ORG, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<List<RespDemoEntityWithSubEntities>> copyToursToDifferentOrg(@RequestBody ReqTransferTour body) {
    if (!appSettings.isMigrationFlatSet()) {
      log.error("Migration requested but flag not set.");
      throw new ResponseStatusException(HttpStatusCode.valueOf(404));
    }
    List<RespDemoEntityWithSubEntities> respDemoEntityWithScreens = tourService.copyToursToDifferentOrg(body);
    return ApiResp.<List<RespDemoEntityWithSubEntities>>builder().status(ApiResp.ResponseStatus.Success).data(respDemoEntityWithScreens).build();
  }
}
