package com.sharefable.api.transport;

import com.sharefable.api.common.Utils;
import com.sharefable.api.entity.MediaProcessingInfo;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.InvocationTargetException;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Slf4j
@GenerateTSDef
public class RespMediaProcessingInfo extends ResponseBase {
    private Long id;
    private String fullFilePath;
    private String transcodedFilePath;
    private MediaProcessingState processingState;
    private String failureReason;


    public static RespMediaProcessingInfo from(MediaProcessingInfo info) {
        try {
            return (RespMediaProcessingInfo) Utils.fromEntityToTransportObject(info);
        } catch (InstantiationException | IllegalAccessException | NoSuchMethodException |
                 InvocationTargetException e) {
            log.error("Can't convert entity to transport object. Error: " + e.getMessage());
            e.printStackTrace();
            return Empty();
        }
    }

    public static RespMediaProcessingInfo Empty() {
        return new RespMediaProcessingInfo();
    }
}
