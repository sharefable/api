package com.sharefable.api.transport.resp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sharefable.api.entity.DemoEntity;
import com.sharefable.api.entity.EntityConfigKV;
import com.sharefable.api.transport.GenerateTSDef;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Slf4j
@GenerateTSDef
public class RespTourWithCc extends RespDemoEntity {
  private RespCommonConfig cc;

  public static RespTourWithCc from(DemoEntity demoEntity, EntityConfigKV entityConfigKV, RespCommonConfig cc) {
    RespTourWithCc resp = (RespTourWithCc) RespDemoEntity.from(demoEntity, entityConfigKV);
//    RespTourWithCc resp = new RespTourWithCc();
//    resp.setCreatedAt(from.getCreatedAt());
//    resp.setUpdatedAt(from.getUpdatedAt());
//    resp.setCreatedBy(from.getCreatedBy());
//    resp.setDisplayName(from.getDisplayName());
//    resp.setDescription(from.getDescription());
//    resp.setRid(from.getRid());
//    resp.setInProgress(from.getInProgress());
//    resp.setResponsive(from.getResponsive());
//    resp.setDeleted(from.getDeleted());
//    resp.setResponsive2(from.getResponsive2());
//    resp.setLastPublishedDate(from.getLastPublishedDate());
//    resp.setAssetPrefixHash(from.getAssetPrefixHash());
//    resp.setOnboarding(from.getOnboarding());
//    resp.setSettings(from.getSettings());
//    resp.setEntityType(from.getEntityType());
//    resp.setPubDataFileName(from.getPubDataFileName());
//    resp.setPubTourEntityFileName(from.getPubTourEntityFileName());
    resp.setCc(cc);
    return resp;
  }
}
