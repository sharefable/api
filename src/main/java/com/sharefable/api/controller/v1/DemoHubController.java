package com.sharefable.api.controller.v1;

import com.sharefable.api.auth.AuthUser;
import com.sharefable.api.common.ApiResp;
import com.sharefable.api.common.TopLevelEntityType;
import com.sharefable.api.controller.Routes;
import com.sharefable.api.entity.User;
import com.sharefable.api.service.EntityService;
import com.sharefable.api.transport.TourDeleted;
import com.sharefable.api.transport.req.ReqEntityPropUpdate;
import com.sharefable.api.transport.req.ReqEntityRid;
import com.sharefable.api.transport.req.ReqNewTour;
import com.sharefable.api.transport.req.ReqRenameGeneric;
import com.sharefable.api.transport.resp.RespCommonConfig;
import com.sharefable.api.transport.resp.RespTour;
import com.sharefable.api.transport.resp.RespUploadUrl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(Routes.API_V1)
@Slf4j
@RequiredArgsConstructor
public class DemoHubController {
  private final EntityService entityService;
  private final WorkspaceController wsController;


  @RequestMapping(value = Routes.CREATE_DEMO_HUB, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<RespTour> createNewDemoHub(@RequestBody ReqNewTour body, @AuthUser User user) {
    ReqNewTour req = body.normalizeDisplayName();
    RespTour tour = entityService.createNewEntity(req, user, TopLevelEntityType.DEMO_HUB);
    return ApiResp.<RespTour>builder().status(ApiResp.ResponseStatus.Success).data(tour).build();
  }

  @RequestMapping(value = Routes.RENAME_DEMO_HUB, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<RespTour> renameDemoHub(@RequestBody ReqRenameGeneric body, @AuthUser User user) {
    RespTour tour = entityService.renameEntity(body, user, TopLevelEntityType.DEMO_HUB);
    return ApiResp.<RespTour>builder().status(ApiResp.ResponseStatus.Success).data(tour).build();
  }

  @RequestMapping(value = Routes.UPDATE_DEMO_HUB_PROP, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<RespTour> updateDemoHubProperty(@RequestBody ReqEntityPropUpdate body, @AuthUser User user) {
    RespTour tour = entityService.updateEntityProperty(body, user, TopLevelEntityType.DEMO_HUB);
    return ApiResp.<RespTour>builder().status(ApiResp.ResponseStatus.Success).data(tour).build();
  }

  @RequestMapping(value = Routes.GET_ALL_DEMO_HUB, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<List<RespTour>> getAllDemoHub(@AuthUser User user) {
    List<RespTour> tour = entityService.getAllEntityForOrg(user.getBelongsToOrg(), TourDeleted.ACTIVE, TopLevelEntityType.DEMO_HUB);
    return ApiResp.<List<RespTour>>builder().status(ApiResp.ResponseStatus.Success).data(tour).build();
  }

  @RequestMapping(value = Routes.GET_DEMO_HUB, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<RespTour> getDemoHub(@RequestParam("rid") String rid) {
    RespTour tour = entityService.getEntityByRid(rid, false, false, TopLevelEntityType.DEMO_HUB);
    return ApiResp.<RespTour>builder().status(ApiResp.ResponseStatus.Success).data(tour).build();
  }

  @RequestMapping(value = Routes.DELETE_DEMO_HUB, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<List<RespTour>> deleteDemoHub(@RequestBody ReqEntityRid body, @AuthUser User user) {
    List<RespTour> respTours = entityService.removeEntity(body, user, TopLevelEntityType.DEMO_HUB);
    return ApiResp.<List<RespTour>>builder().status(ApiResp.ResponseStatus.Success).data(respTours).build();
  }

  @RequestMapping(value = Routes.PUBLISH_DEMO_HUB, method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<RespTour> publishDemoHub(@RequestBody ReqEntityRid body, @AuthUser User user) {
    RespCommonConfig commonConfig = wsController.getCommonConfig().getData();
    RespTour respTour = entityService.publishDemoHub(body, user, commonConfig);
    return ApiResp.<RespTour>builder().status(ApiResp.ResponseStatus.Success).data(respTour).build();
  }

  @RequestMapping(value = Routes.RECORD_EDIT_DEMO_HUB, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResp<RespUploadUrl> recordDemoHubEdits(@RequestParam("rid") String rid, @AuthUser User user) {
    RespUploadUrl respTours = entityService.getPreSignedUrlToUpdateDemoHub(rid, user);
    return ApiResp.<RespUploadUrl>builder().status(ApiResp.ResponseStatus.Success).data(respTours).build();
  }
}
