package com.sharefable.api.transport;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@GenerateTSDef
@SuperBuilder(toBuilder = true)
@Data
@EqualsAndHashCode(callSuper = true)
public class VideoTranscodingJobInfo extends JobProcessingInfo {
    public static final String DISCRIMINATOR = "TRANSCODE_VIDEO";
    private String sourceFilePath;
    private String processedFilePath;
    private String sub;

    @Override
    public String getType() {
        return DISCRIMINATOR;
    }
}
