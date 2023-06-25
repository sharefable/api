package com.sharefable.api.transport;

import com.fasterxml.jackson.annotation.JsonValue;

@GenerateTSDef
public enum JobType {
    VIDEO_TRANSCODING(0),
    IMG_RESIZING(1);

    public final Integer value;

    JobType(Integer value) {
        this.value = value;
    }

    @JsonValue
    public int getValue() {
        return value;
    }
}
