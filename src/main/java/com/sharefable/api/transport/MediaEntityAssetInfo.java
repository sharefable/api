package com.sharefable.api.transport;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

@GenerateTSDef
@Builder
@Data
@EqualsAndHashCode(callSuper = true)
public class MediaEntityAssetInfo extends EntityAssetInfo {
    public static final String DISCRIMINATOR = "media_info";
    private String[] fullFilePaths;
    private Boolean deletable = true;

    @Override
    public String getType() {
        return DISCRIMINATOR;
    }
}
