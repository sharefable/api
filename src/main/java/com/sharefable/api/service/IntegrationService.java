package com.sharefable.api.service;

import com.sharefable.api.entity.EntityBase;
import com.sharefable.api.entity.PlatformIntegration;
import com.sharefable.api.entity.TenantIntegration;
import com.sharefable.api.repo.PlatformIntegrationRepo;
import com.sharefable.api.repo.TenantIntegrationRepo;
import com.sharefable.api.transport.ReqAddOrUpdatePlatformIntegrationConfig;
import com.sharefable.api.transport.ReqCreateOrUpdateTenantIntegration;
import com.sharefable.api.transport.RespPlatformIntegration;
import com.sharefable.api.transport.RespTenantIntegration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

@Service
@Slf4j
@RequiredArgsConstructor
public class IntegrationService {
  private final PlatformIntegrationRepo platformIntegrationRepo;
  private final TenantIntegrationRepo tenantIntegrationRepo;

  @Transactional
  public void addOrUpdatePlatformIntegration(ReqAddOrUpdatePlatformIntegrationConfig req) {
    Iterable<PlatformIntegration> allInstalledIntegrations = platformIntegrationRepo.findAll();
    PlatformIntegration integration = null;
    for (PlatformIntegration installedIntegration : allInstalledIntegrations) {
      if (StringUtils.equalsIgnoreCase(installedIntegration.getType(), req.type())) {
        integration = installedIntegration;
      }
    }

    if (integration == null) {
      integration = PlatformIntegration.builder()
        .type(req.type())
        .build();
    }

    integration.setName(req.name());
    integration.setIcon(req.icon());
    integration.setDescription(req.description());
    integration.setDisabled(req.disabled());
    integration.setPlatformConfig(req.config());

    platformIntegrationRepo.save(integration);
  }

  @Transactional
  public List<RespPlatformIntegration> getIntegrationsForOrg(Long orgId) {
    Iterable<PlatformIntegration> platformIntegrations = platformIntegrationRepo.findAll();
    List<Long> integrationIds = StreamSupport.stream(platformIntegrations.spliterator(), false).map(EntityBase::getId).toList();
    List<TenantIntegration> tenantIntegrations = tenantIntegrationRepo.getTenantIntegrationsByOrgIdAndIntegrationIdIn(orgId, integrationIds);
    HashMap<Long, List<TenantIntegration>> hm = new HashMap<>(tenantIntegrations.size());
    for (TenantIntegration tenantIntegration : tenantIntegrations) {
      List<TenantIntegration> ti;
      if ((ti = hm.get(tenantIntegration.getIntegrationId())) == null) {
        ti = new ArrayList<>();
      }
      ti.add(tenantIntegration);
      hm.put(tenantIntegration.getIntegrationId(), ti);
    }


    return StreamSupport.stream(platformIntegrations.spliterator(), false).map(pi ->
      RespPlatformIntegration.from(pi, hm.getOrDefault(pi.getId(), List.of()))
    ).toList();
  }

  public RespTenantIntegration addOrCreateTenantIntegration(Long orgId, ReqCreateOrUpdateTenantIntegration req) {
    Iterable<PlatformIntegration> platformIntegrations = platformIntegrationRepo.findAll();
    PlatformIntegration pi = null;
    for (PlatformIntegration platformIntegration : platformIntegrations) {
      if (StringUtils.equals(platformIntegration.getType(), req.getIntegrationType())) {
        pi = platformIntegration;
      }
    }

    if (pi == null) {
      log.error("Tried to add tenant integration for a platform integration that does not exist. type=[{}]", req.getIntegrationType());
      return null;
    }

    TenantIntegration ti;
    if (req.getTenantIntegrationId() != null) {
      Optional<TenantIntegration> maybeTi = tenantIntegrationRepo.findById(req.getTenantIntegrationId());
      if (maybeTi.isEmpty()) {
        log.error("Tried to update tenant integration that does not exist. id=[{}]", req.getTenantIntegrationId());
        return null;
      }
      ti = maybeTi.get();
    } else {
      ti = TenantIntegration.builder()
        .orgId(orgId)
        .disabled(false)
        .integrationId(pi.getId())
        .build();
    }

    if (StringUtils.isBlank(req.getEvent())) ti.setEvent(req.getEvent());
    if (req.getDisabled() != null) ti.setDisabled(req.getDisabled());
    if (req.getTenantConfig() != null) ti.setTenantConfig(req.getTenantConfig());

    return RespTenantIntegration.from(tenantIntegrationRepo.save(ti));
  }
}
