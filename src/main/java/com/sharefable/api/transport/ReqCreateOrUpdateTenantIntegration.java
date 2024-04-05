package com.sharefable.api.transport;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@GenerateTSDef
public class ReqCreateOrUpdateTenantIntegration {
  String integrationType;
  Long tenantIntegrationId;
  Long relayId;
  String event;
  Boolean disabled;
  Map<String, Object> tenantConfig;
}
