package com.sharefable.api.common;

import lombok.Builder;
import lombok.Data;

import java.sql.Timestamp;
import java.util.List;

@Data
@Builder
public class VanityDomain {
  private String domainName;
  private Timestamp createdAt;
  private String cluster;
  private VanityDomainDeployedOn deployedOn;
  private VanityDomainDeploymentStatus status;
  private List<VanityDomainRecords> records;
}
