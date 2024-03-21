package com.sharefable.api.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Set;

@Entity
@Table(name = "house_lead_info")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@SuperBuilder(toBuilder = true)
public class HouseLeadInfo extends EntityBase {
  private Long orgId;

  private String leadEmailId;

  @OneToMany(cascade = CascadeType.ALL)
  @JoinColumn(name = "house_lead_id", nullable = false)
  private Set<Lead360> info360;
}
