package com.sharefable.api.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class EndpointConfig implements Serializable {
    private boolean isBlocked = false;
    private String isBlockedReason = "";
}
