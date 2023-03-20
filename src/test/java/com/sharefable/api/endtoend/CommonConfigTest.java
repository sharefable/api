package com.sharefable.api.endtoend;

import com.sharefable.api.common.ApiResp;
import com.sharefable.api.controller.Routes;
import com.sharefable.api.transport.RespCommonConfig;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

public class CommonConfigTest extends TestWithRunnerAndSetup{
    @SneakyThrows
    @Test
    void testCommonCongif() {
        ApiResp<RespCommonConfig> config = sendRequest(
                Routes.API_V1 + Routes.GET_COMMON_CONFIG,
                HttpMethod.GET,
                RespCommonConfig.class
        );

        Assertions.assertEquals(ApiResp.ResponseStatus.Success, config.getStatus());
    }
}
