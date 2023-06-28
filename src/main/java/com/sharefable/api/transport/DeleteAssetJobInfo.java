package com.sharefable.api.transport;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@GenerateTSDef
@SuperBuilder(toBuilder = true)
@Data
@EqualsAndHashCode(callSuper = true)
public class DeleteAssetJobInfo extends JobProcessingInfo {

    public static final String DISCRIMINATOR = "DELETE_ASSET";

    private String filePath;

    @Override
    public String getType() {
        return DISCRIMINATOR;
    }
}
