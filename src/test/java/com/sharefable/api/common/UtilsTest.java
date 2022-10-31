package com.sharefable.api.common;

import lombok.SneakyThrows;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

class UtilsTest {

    @Test
    void normalizeProjectName() {
        String displayName = "Hello / world ___";
        String nName = Utils.normalizeProjectName(displayName);
        Assertions.assertEquals("hello_world____", nName);
    }

    @Test
    void mediaTypeTest() {
        MediaType mediaType = MediaType.parseMediaType("nonenope/hii;a=b");
        System.out.println(mediaType.getType() + " :: " + mediaType.getSubtype() + " :: " + mediaType.getSubtypeSuffix());
        System.out.println(mediaType.getParameter("a"));
        System.out.println(mediaType);
    }

    @Test
    void getNearestMap() {
        Map<String, String> m1 = new HashMap<>();
        m1.put("ts", "2973498");
        m1.put("active", "1");
        m1.put("ref", "hn");

        Map<String, String> m2 = new HashMap<>();
        m2.put("ts", "09725");
        m2.put("ref", "ph");
        m2.put("cb", "none");

        ArrayList<Map<String, String>> list = new ArrayList<>();
        list.add(m1);
        list.add(m2);

        HashMap<String, String> matchWith = new HashMap<>();

        int nearestMapIndex = Utils.getNearestMap(list, matchWith);
        Assertions.assertEquals(0, nearestMapIndex);

        matchWith = new HashMap<>();
        matchWith.put("cb", "none");
        nearestMapIndex = Utils.getNearestMap(list, matchWith);
        Assertions.assertEquals(1, nearestMapIndex);


        matchWith = new HashMap<>();
        matchWith.put("active", "1");
        matchWith.put("cb", "default");
        nearestMapIndex = Utils.getNearestMap(list, matchWith);
        Assertions.assertEquals(0, nearestMapIndex);
    }

    @Test
    void removeTrailingPathSeparatorTest() {
        String path = Utils.removeTrailingPathSeparator("/new/project");
        Assertions.assertEquals("/new/project", path);

        path = Utils.removeTrailingPathSeparator("/new/project/");
        Assertions.assertEquals("/new/project", path);

        path = Utils.removeTrailingPathSeparator("/new/project///");
        Assertions.assertEquals("/new/project", path);

        path = Utils.removeTrailingPathSeparator("/");
        Assertions.assertEquals("/", path);

        path = Utils.removeTrailingPathSeparator("");
        Assertions.assertEquals("/", path);
    }

    @SneakyThrows
    @Test
    void getFullQualifiedAssetPathTest() {
        String path = Utils.getQualifiedAssetPath(new URL("https://home.acme.com/hello?a=1"), false);
        Assertions.assertEquals("home.acme.com/hello", path);

        path = Utils.getQualifiedAssetPath(new URL("http://home.acme.com:8081/hello#frag?a=1"), false);
        Assertions.assertEquals("home.acme.com:8081/hello", path);

        path = Utils.getQualifiedAssetPath(new URL("https://home.acme.com/hello?a=1"), true);
        Assertions.assertEquals("/hello", path);

        path = Utils.getQualifiedAssetPath(new URL("http://home.acme.com:8081/hello#frag?a=1"), true);
        Assertions.assertEquals("/hello", path);
    }

    @Test
    @SneakyThrows
    void isSameOriginTest() {
        boolean sameOrigin = Utils.isSameOrigin(
            new URL("http://localhost:8080/home"),
            new URL("http://localhost:8080")
        );
        Assertions.assertTrue(sameOrigin);

        sameOrigin = Utils.isSameOrigin(
            new URL("http://localhost:8080/home"),
            new URL("http://localhost:8080/query.js")
        );
        Assertions.assertTrue(sameOrigin);

        sameOrigin = Utils.isSameOrigin(
            new URL("http://localhost:8080/home"),
            new URL("http://localhost/query.js")
        );
        Assertions.assertFalse(sameOrigin);

        sameOrigin = Utils.isSameOrigin(
            new URL("http://localhost:8080/home"),
            new URL("http://api.shf.com/query.js")
        );
        Assertions.assertFalse(sameOrigin);
    }

    @Test
    @SneakyThrows
    void isSameUrl() {
        boolean sameUrl = Utils.isSameUrl(
            new URL("http://localhost:8080/home"),
            new URL("http://localhost:8080")
        );
        Assertions.assertFalse(sameUrl);

        sameUrl = Utils.isSameUrl(
            new URL("http://localhost:8080/home"),
            new URL("http://localhost/home")
        );
        Assertions.assertFalse(sameUrl);

        sameUrl = Utils.isSameUrl(
            new URL("http://localhost:8080/home"),
            new URL("http://localhost:8080/home ")
        );
        Assertions.assertTrue(sameUrl);

        sameUrl = Utils.isSameUrl(
            new URL("http://localhost:8080/home#abc?a=1"),
            new URL("http://localhost:8080/home#cde?b=c&d")
        );
        Assertions.assertTrue(sameUrl);
    }

    @Test
    @SneakyThrows
    void test2() {
//        String urlStr = "http://localhost:8080/some/path/1#123?a=1&b=2&c";
        String urlStr = "http://localhost:3000/usage";

        URI uri = new URI(urlStr);
        System.out.println(uri.getFragment());
        System.out.println(uri.getRawQuery());
//        System.out.println(uri.getHost());
//        System.out.println(uri.getPath());
//        System.out.println(uri.getFragment());
//        System.out.println(uri.g());
//        URL url = new URL(urlStr);
//        System.out.println(url.getPath());
//        System.out.println(url.getHost());
//        System.out.println(url.getPort());
//        System.out.println(url.toURI().getHost());

//            String str = "count=1&ofs=1&req0_data=%5B%22AnalyticsRealtimeReport%2Frt-realtime%22%2C%22t%3A%3A1%3A0%3A%2Cot%3A%3A0%3A4%3A%2Ct%3A10%3A1%3A5%3A%22%2C%22%22%2C%22a175445601w243254508p226541679%22%5D";
//            String s = new String(Base64.getDecoder().decode(str));
//            System.out.println(s);
//            try {
//                String decode = URLDecoder.decode(str, StandardCharsets.UTF_8.name());
//                System.out.println(decode);
//            } catch (UnsupportedEncodingException e) {
//                throw new RuntimeException(e);
//            }


//        String urlStr = "https://analytics.google.com/analytics/realtime/v3?VER=8&key=a175445601w243254508p226541679&ds=a175445601w243254508p226541679&pageId=AnalyticsRealtimeReport%2Frt-realtime&q=t%3A%3A1%3A0%3A%2Cot%3A%3A0%3A4%3A%2Ct%3A10%3A1%3A5%3A&authuser=0&hl=en_GB&f&SID=7ttJ_J8q0icYPRYjWHEn8Q&RID=70700&AID=0&zx=60aj15l7p2x8&t=1";
//        URL url1 = new URL(urlStr);
//        Map<String, String> map = UriComponentsBuilder.fromUri(url1.toURI()).build().getQueryParams().toSingleValueMap();
//        map.forEach((key, val) -> {
//            String decode = null;
//            if (val != null) {
//                try {
//                    decode = URLDecoder.decode(val, StandardCharsets.UTF_8.name());
//                    System.out.println(key + " :: " + decode);
//                } catch (UnsupportedEncodingException e) {
//                    throw new RuntimeException(e);
//                }
//            } else {
//                System.out.println(key + " :: " + val);
//            }
//        });
    }
}
