package com.sharefable.api.common.content;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.net.MalformedURLException;
import java.net.URL;

class FileNameResolverTest {
    @Test
    void genFileName() throws MalformedURLException {
        ProxyAssetFileNameResolver resolver1 = new ProxyAssetFileNameResolver(
            new URL("https://cdn.letsflyby.com"),
            true
        );
        Assertions.assertTrue(
            resolver1.getFileName().matches("assets/" + ProxyAssetFileNameResolver.INDEX_FILE + "_[0-9a-zA-Z]+"),
            "filename: " + resolver1.getFileName()
        );

        resolver1 = new ProxyAssetFileNameResolver(
            new URL("https://cdn.letsflyby.com/"),
            true
        );
        Assertions.assertTrue(
            resolver1.getFileName().matches("assets/" + ProxyAssetFileNameResolver.INDEX_FILE + "_[0-9a-zA-Z]+"),
            "filename: " + resolver1.getFileName()
        );


        resolver1 = new ProxyAssetFileNameResolver(
            new URL("https://cdn.letsflyby.com/app"),
            true
        );
        Assertions.assertTrue(
            resolver1.getFileName().matches("assets/app_" + ProxyAssetFileNameResolver.INDEX_FILE + "_[0-9a-zA-Z]+"),
            "filename: " + resolver1.getFileName()
        );

        resolver1 = new ProxyAssetFileNameResolver(
            new URL("https://cdn.letsflyby.com/app/home"),
            false
        );
        Assertions.assertTrue(
            resolver1.getFileName().matches("assets/app_home_[0-9a-zA-Z]+"),
            "filename: " + resolver1.getFileName()
        );

        resolver1 = new ProxyAssetFileNameResolver(
            new URL("https://cdn.letsflyby.com/app/home/main.js"),
            false
        );
        Assertions.assertTrue(
            resolver1.getFileName().matches("assets/app_home_main_[0-9a-zA-Z]+\\.js"),
            "filename: " + resolver1.getFileName()
        );

        resolver1 = new ProxyAssetFileNameResolver(
            new URL("https://cdn.letsflyby.com/app/home/main.js?fallback=some&ts=284&empt"),
            false
        );
        Assertions.assertTrue(
            resolver1.getFileName().matches("assets/app_home_main_[0-9a-zA-Z]+\\.js"),
            "filename: " + resolver1.getFileName()
        );
    }
}
