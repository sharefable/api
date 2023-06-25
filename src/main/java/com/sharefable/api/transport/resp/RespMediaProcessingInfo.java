package com.sharefable.api.transport.resp;

import com.sharefable.api.transport.GenerateTSDef;
import com.sharefable.api.transport.MediaProcessingState;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@ToString
@SuperBuilder(toBuilder = true)
@GenerateTSDef
public class RespMediaProcessingInfo extends ResponseBase {
    private Long id;
    private String fullFilePath;
    private String transcodedFilePath;
    private MediaProcessingState processingState;
    private String failureReason;
}
