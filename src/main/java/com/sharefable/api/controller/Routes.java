package com.sharefable.api.controller;

public interface Routes {
    // sfa -> [s]hare[f]able [a]pi 20[22]; avr1 -> [a]pi [v]e[r]sion
    String API_V1 = "/sfa22/avr1";

    String HEALTH = "/health";

    String NEW_PROJECT = "/project/new";

    String GET_ALL_PROJECTS = "/projects";

    String GET_PROJECT = "/project/{id}";

    String UPDATE_PROJECT = "/project/update/{id}";

    String NEW_ASSET = "/asset/new/{id}";

    String GET_PROXY_ASSET_BY_ID = "/asset/get/{projectId}/{assetId}";

    String GET_ASSET_MAPPING_BY_ID = "/asset/mapping/{projectId}/{assetId}";

    String GET_ALL_PROXY_MAPPING = "/assets/project/{id}";

    String GET_CMN_ASSET = "/asset/cmn/{type}/{name}";

    String CMN_REQ_BLOCKED = "/cmn/reqblocked";
}
