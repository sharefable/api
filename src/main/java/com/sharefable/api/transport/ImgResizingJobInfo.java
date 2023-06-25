package com.sharefable.api.transport;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@GenerateTSDef
@Builder
@Data
public class ImgResizingJobInfo extends JobProcessingInfo {
    public static final String DISCRIMINATOR = "RESIZE_IMG";

    private String resolution;

    @Override
    public String getType() {
        return DISCRIMINATOR;
    }
}
