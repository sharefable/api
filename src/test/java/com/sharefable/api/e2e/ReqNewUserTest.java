package com.sharefable.api.e2e;

import com.sharefable.api.common.ApiResp;
import com.sharefable.api.controller.Routes;
import com.sharefable.api.transport.ReqNewUser;
import com.sharefable.api.transport.RespUser;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

public class ReqNewUserTest extends TestWithRunnerAndSetup{
    @SneakyThrows
    @Test
    void testNewUser() {
        ReqNewUser reqNewUser = new ReqNewUser("Alan", "bucks",
                "alanbucks@gmail.com",null,1L);

        String str = mapToJson(reqNewUser);
        ApiResp<RespUser>  respUser = sendRequest(
                Routes.API_V1 + Routes.NEW_USER,
                HttpMethod.POST,
                str,
                RespUser.class
        );

        Assertions.assertEquals("alanbucks@gmail.com",respUser.getData().getEmail());
        Assertions.assertEquals(ApiResp.ResponseStatus.Success, respUser.getStatus());
    }

    @SneakyThrows
    @Test
    void testNewUserWithoutFirstNameAndEmail() {
        ReqNewUser reqNewUser = new ReqNewUser("", "bucks",
                "",null,1L);

        String str = mapToJson(reqNewUser);
        ApiResp<RespUser> respUser = sendRequest(
                Routes.API_V1 + Routes.NEW_USER,
                HttpMethod.POST,
                str,
                RespUser.class
        );

        Assertions.assertEquals(ApiResp.ResponseStatus.Failure, respUser.getStatus());
    }

    @SneakyThrows
    @Test
    void testGetUser() {
        ReqNewUser reqNewUser = new ReqNewUser("Alan", "white",
                "alanwhite@gmail.com",null,1L);

        String str = mapToJson(reqNewUser);
        ApiResp<RespUser> respUser = sendRequest(
                Routes.API_V1 + Routes.NEW_USER,
                HttpMethod.POST,
                str,
                RespUser.class
        );

        Assertions.assertEquals("alanwhite@gmail.com",respUser.getData().getEmail());
        Assertions.assertEquals(ApiResp.ResponseStatus.Success, respUser.getStatus());

        ApiResp<RespUser> getUser= sendRequest(
                Routes.API_V1 + Routes.GET_USER + "?id=" + respUser.getData().getId(),
                HttpMethod.GET,
                RespUser.class
        );

        Assertions.assertEquals("alanwhite@gmail.com",respUser.getData().getEmail());
        Assertions.assertEquals(ApiResp.ResponseStatus.Success, getUser.getStatus());
    }

    @SneakyThrows
    @Test
    void testGetUserWithNonExistingUserId() {

        long userId = 1L;
        ApiResp<RespUser> getUser= sendRequest(
                Routes.API_V1 + Routes.GET_USER + "?id=" + userId,
                HttpMethod.GET,
                RespUser.class
        );

        Assertions.assertEquals(ApiResp.ErrorCode.NotFound, getUser.getErrCode());
    }
}
