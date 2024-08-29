package com.sharefable.api.common;

import com.chargebee.models.Subscription;
import com.sharefable.api.transport.GenerateTSDef;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@GenerateTSDef
public class CreditInfo {
  private Subscription.Status status;
  private String planId;
  private Integer value;
  private Date updatedAt;
}
