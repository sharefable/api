package com.sharefable.api.e2e;

import com.sharefable.api.common.ApiResp;
import com.sharefable.api.controller.Routes;
import com.sharefable.api.transport.RespCommonConfig;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

@Slf4j
public class RespCommonConifgTest extends TestWithRunnerAndSetup{
    @SneakyThrows
    @Test
    void testCommonCongif() {

        ApiResp<RespCommonConfig> config = sendRequest(
                Routes.API_V1 + Routes.GET_COMMON_CONFIG,
                HttpMethod.GET,
                RespCommonConfig.class
        );

        log.warn(">>> Test {}", config.getData().getLatestSchemaVersion());

        Assertions.assertNotNull(config.getData().getCommonAssetPath());
        Assertions.assertNotNull(config.getData().getScreenAssetPath());
        Assertions.assertNotNull(config.getData().getTourAssetPath());
        Assertions.assertNotNull(config.getData().getDataFileName());
        Assertions.assertNotNull(config.getData().getEditFileName());
        Assertions.assertNotNull(config.getData().getLatestSchemaVersion());
        Assertions.assertEquals(ApiResp.ResponseStatus.Success, config.getStatus());
    }
}
