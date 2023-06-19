package com.sharefable.api.entity;

import com.sharefable.api.transport.MediaProcessingState;
import com.sharefable.api.transport.RespMediaProcessingInfo;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "media_processing_info")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@TransportObjRef(cls = RespMediaProcessingInfo.class)
public class MediaProcessingInfo extends EntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(updatable = false, nullable = false)
    private Long id;

    @Column(nullable = false)
    private String qualifiedFilePath;

    @Column(nullable = false)
    private String fullFilePath;

    @Enumerated(value = EnumType.ORDINAL)
    @Column(nullable = false)
    private MediaProcessingState processingStatus;

    private Integer retryCount;

    private String failureReason;

    @Column(columnDefinition = "json")
    private Object postprocessInfo;
}
