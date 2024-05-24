package com.sharefable.api.transport.resp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sharefable.api.common.VanityDomain;
import com.sharefable.api.common.VanityDomainDeploymentStatus;
import com.sharefable.api.common.VanityDomainRecords;
import com.sharefable.api.transport.GenerateTSDef;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;

import java.sql.Timestamp;
import java.util.List;

@Data
@NoArgsConstructor
@Slf4j
@GenerateTSDef
@SuperBuilder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RespVanityDomain {
  private String domainName;
  private Timestamp createdAt;
  private VanityDomainDeploymentStatus status;
  private List<VanityDomainRecords> records;

  public static RespVanityDomain from(VanityDomain vanityDomain) {
    RespVanityDomain resp = new RespVanityDomain();
    resp.setDomainName(vanityDomain.getDomainName());
    resp.setRecords(vanityDomain.getRecords());
    resp.setStatus(vanityDomain.getStatus());
    resp.setCreatedAt(vanityDomain.getCreatedAt());
    return resp;
  }
}
