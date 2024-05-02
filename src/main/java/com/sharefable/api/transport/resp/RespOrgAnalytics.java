package com.sharefable.api.transport.resp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sharefable.api.transport.CtaMappedWithUrl;
import com.sharefable.api.transport.GenerateTSDef;
import com.sharefable.api.transport.LeadCountMappingWithDate;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Data
@NoArgsConstructor
@Slf4j
@GenerateTSDef
@SuperBuilder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RespOrgAnalytics {
  List<LeadCountMappingWithDate> leadsByYmd;
  List<CtaMappedWithUrl> ctaCountMappedWithUrl;
  Long leadCount;
  Long ctaCount;
}
