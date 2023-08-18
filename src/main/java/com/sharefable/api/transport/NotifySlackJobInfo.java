package com.sharefable.api.transport;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@GenerateTSDef
@SuperBuilder(toBuilder = true)
@Data
public class NotifySlackJobInfo extends JobProcessingInfo {

    public static final String DISCRIMINATOR = "NF";

    private String eventName;

    private String emailId;

    private String orgStatus;

    @Override
    public String getType() {
        return DISCRIMINATOR;
    }
}
