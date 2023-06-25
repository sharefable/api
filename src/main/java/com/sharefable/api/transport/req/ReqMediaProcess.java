package com.sharefable.api.transport.req;


import com.sharefable.api.transport.GenerateTSDef;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.Optional;

@Data
@NoArgsConstructor
@AllArgsConstructor
@GenerateTSDef
public class ReqMediaProcess {
    private Optional<String> qualifiedPath;

    private String path;

    private ReqEntityAssetAssn assn;


    public ReqMediaProcess normalize() {
        String nPath = path.replace("https://", "");
        int length = nPath.length();
        // database field  contains 255 character, take last 255 chars
        String trimmedPath = StringUtils.substring(nPath, Math.max(0, length - 255), length);
        return new ReqMediaProcess(Optional.of(trimmedPath), path, assn);
    }
}
