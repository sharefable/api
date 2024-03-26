package com.sharefable.api.service;

import com.sharefable.api.entity.HouseLeadInfo;
import com.sharefable.api.entity.Lead360;
import com.sharefable.api.repo.HouseLeadInfoRepo;
import com.sharefable.api.repo.Lead360Repo;
import com.sharefable.api.transport.req.ReqHouseLeadInfoWithInfo360;
import com.sharefable.api.transport.req.ReqLead360;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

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
  public void saveLead360(ReqHouseLeadInfoWithInfo360 body) {
    Optional<HouseLeadInfo> maybeHouseLeadInfo = houseLeadInfoRepo.findByOrgIdAndLeadEmailId(body.getOrgId(), body.getLeadEmailId());
    if (maybeHouseLeadInfo.isEmpty()) {
      log.warn("House lead info is not present for lead with org id [ {} ] and email [ {} ] ", body.getOrgId(), body.getLeadEmailId());
      return;
    }
    HouseLeadInfo houseLeadInfo = maybeHouseLeadInfo.get();
    for (ReqLead360 reqLead360 : body.getInfo360()) {
      List<Lead360> lead360List = lead360Repo.findLead360ByTourId(reqLead360.getTourId());
      Set<Lead360> info360s = houseLeadInfo.getInfo360();
      if (lead360List.isEmpty()) {
        log.warn("Lead 360 is not present for the tour id {}", reqLead360.getTourId());
        continue;
      }
      Lead360 lead = null;
      for (Lead360 lead360 : lead360List) {
        if (info360s.contains(lead360)) {
          lead = lead360;
          System.out.println(lead360);
          break;
        }
      }

      if (lead != null) {
        lead.setTourId(reqLead360.getTourId());
        lead.setDemoVisited(reqLead360.getDemoVisited());
        lead.setSessionsCreated(reqLead360.getSessionsCreated());
        lead.setLastInteractedAt(reqLead360.getLastInteractedAt());
        lead.setTimeSpentSec(reqLead360.getTimeSpentSec());
        lead.setCtaClickRate(reqLead360.getCtaClickRate());
        lead.setCompletionPercentage(reqLead360.getCompletionPercentage());
        houseLeadInfo.getInfo360().add(lead);
      } else {
        lead = Lead360.builder()
          .tourId(reqLead360.getTourId())
          .demoVisited(reqLead360.getDemoVisited())
          .sessionsCreated(reqLead360.getSessionsCreated())
          .lastInteractedAt(reqLead360.getLastInteractedAt())
          .timeSpentSec(reqLead360.getTimeSpentSec())
          .completionPercentage(reqLead360.getCompletionPercentage())
          .ctaClickRate(reqLead360.getCtaClickRate())
          .build();
        houseLeadInfo.getInfo360().add(lead);
      }
    }
    houseLeadInfoRepo.save(houseLeadInfo);
  }
}
