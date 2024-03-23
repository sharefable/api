package com.sharefable.api.service;

import com.sharefable.api.entity.HouseLeadInfo;
import com.sharefable.api.entity.Lead360;
import com.sharefable.api.repo.HouseLeadInfoRepo;
import com.sharefable.api.repo.Lead360Repo;
import com.sharefable.api.transport.req.ReqLead360;
import com.sharefable.api.transport.req.ReqListLead360;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Slf4j
public class Lead360Service {
  private final Lead360Repo lead360Repo;

  private final HouseLeadInfoRepo houseLeadInfoRepo;

  @Autowired
  public Lead360Service(Lead360Repo lead360Repo, HouseLeadInfoRepo houseLeadInfoRepo) {
    this.lead360Repo = lead360Repo;
    this.houseLeadInfoRepo = houseLeadInfoRepo;
  }

  @Transactional
  public void saveLead360(ReqListLead360 body) {
    Optional<HouseLeadInfo> maybeHouseLeadInfo = houseLeadInfoRepo.findById(body.getReqLead360().get(0).getHouseLeadId());
    if (maybeHouseLeadInfo.isEmpty()) {
      log.warn("House lead info is not present");
      return;
    }
    HouseLeadInfo houseLeadInfo = maybeHouseLeadInfo.get();
    for (ReqLead360 reqLead360 : body.getReqLead360()) {
      if (reqLead360.getId().isEmpty()) {
        Lead360 lead = Lead360.builder()
          .demoVisited(reqLead360.getDemoVisited())
          .sessionsCreated(reqLead360.getSessionsCreated())
          .lastInteractedAt(reqLead360.getLastInteractedAt())
          .timeSpentSec(reqLead360.getTimeSpentSec())
          .completionPercentage(reqLead360.getCompletionPercentage())
          .ctaClickRate(reqLead360.getCtaClickRate())
          .tourId(reqLead360.getTourId())
          .build();
        houseLeadInfo.getInfo360().add(lead);
      } else {
        Optional<Lead360> maybeLead360 = lead360Repo.findById(reqLead360.getId().get());
        if (maybeLead360.isPresent()) {
          Lead360 lead = maybeLead360.get();
          lead.setDemoVisited(reqLead360.getDemoVisited());
          lead.setSessionsCreated(reqLead360.getSessionsCreated());
          lead.setLastInteractedAt(reqLead360.getLastInteractedAt());
          lead.setTimeSpentSec(reqLead360.getTimeSpentSec());
          lead.setCtaClickRate(reqLead360.getCtaClickRate());
          lead.setCompletionPercentage(reqLead360.getCompletionPercentage());
          houseLeadInfo.getInfo360().add(lead);
        }
      }
    }
    houseLeadInfoRepo.save(houseLeadInfo);
  }
}
