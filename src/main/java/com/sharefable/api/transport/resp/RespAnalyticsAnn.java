package com.sharefable.api.transport.resp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sharefable.api.transport.GenerateTSDef;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@SuperBuilder(toBuilder = true)
@GenerateTSDef
@JsonInclude(JsonInclude.Include.NON_NULL)
@Slf4j
public class RespAnalyticsAnn extends ResponseBase {
    // Need to return json data from here
    private long allViews;
    private String errorMessage;

    public static RespAnalyticsAnn from(long id) {
        return RespAnalyticsAnn.builder()
                .allViews(id)
                .build();
    }

    public static RespAnalyticsAnn Empty() {
        return new RespAnalyticsAnn();
    }
}
