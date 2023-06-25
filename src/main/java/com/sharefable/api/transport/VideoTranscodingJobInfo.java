package com.sharefable.api.transport;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

@GenerateTSDef
@Builder
@Data
@EqualsAndHashCode(callSuper = true)
public class VideoTranscodingJobInfo extends JobProcessingInfo {
    public static final String DISCRIMINATOR = "TRANSCODE_VIDEO";
    private String fullFileName;
    private String processedFilePath;
    private String sub;

    @Override
    public String getType() {
        return DISCRIMINATOR;
    }
}
