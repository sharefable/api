package com.sharefable.api.common;

import org.springframework.http.MediaType;

import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface Utils {
    static String normalizeProjectName(String name) {
        // 255 because name column is db is of varchar(255) length
        String lcName = name.substring(0, Math.min(255, name.length())).toLowerCase();
        return lcName.replaceAll("[\\W]+|_", "_");
    }

    static boolean isHtml(MediaType media) {
        return media.getSubtype().equalsIgnoreCase("html");
    }

    static boolean isText(MediaType media) {
        return media.getType().equalsIgnoreCase("text")
            || media.getType().equalsIgnoreCase("application");
    }

    // https://stackoverflow.com/a/17183247
    static String getShortUUID() {
        return Long
            .toString(UUID.randomUUID().getLeastSignificantBits(), Character.MAX_RADIX)
            .replaceAll("-", "");
    }


    // Nearest map is the map from the list of maps, which is most similar with the matchWith map
    // Similarity is figured out by checking if the key is present in both the map and the value is same or not
    static int getNearestMap(List<Map<String, String>> maps, Map<String, String> matchWith) {
        int largestScore = -1;
        int largestScoreIndex = -1;
        for (int i = 0; i < maps.size(); i++) {
            Map<String, String> map = maps.get(i);
            int score = 0;
            if (map != null) {
                for (String key : map.keySet()) {
                    if (matchWith.containsKey(key)) {
                        score += 1;
                        if (map.get(key).equals(matchWith.get(key))) {
                            score += 1;
                        }
                    }
                }
            }
            if (score > largestScore) {
                largestScore = score;
                largestScoreIndex = i;
            }
        }

        return largestScoreIndex;
    }

    static boolean isStrEmpty(String str) {
        return str == null || str.trim().equals("");
    }

    static String removeTrailingPathSeparator(String path) {
        int len = path.length();
        int i = len - 1;
        for (; i >= 0; i--) {
            if (path.charAt(i) != '/') {
                break;
            }
        }

        if (i < len - 1) {
            path = path.substring(0, i + 1);
        }

        return path.equalsIgnoreCase("") ? "/" : path;
    }

    static String getOriginStr(URL url) {
        String host = url.getHost();
        int port = url.getPort();

        if (port == -1) {
            return host;
        }
        return host + ":" + port;
    }

    static String getQualifiedAssetPath(URL url, boolean shouldPrefixHost) {
        String path = url.getPath();
        if (shouldPrefixHost) {
            return path;
        }
        return getOriginStr(url) + path;
    }

    static boolean isSameOrigin(URL url1, URL url2) {
        boolean sameHost = url1.getHost().equalsIgnoreCase(url2.getHost());
        boolean samePort = url1.getPort() == url2.getPort();
        return sameHost && samePort;
    }

    static boolean isSameUrl(URL url1, URL url2) {
        boolean sameOrigin = isSameOrigin(url1, url2);
        boolean samePath = url1.getPath().equalsIgnoreCase(url2.getPath());
        return sameOrigin && samePath;
    }

    static void decodeQueryParamsInPlace(Map<String, String> queryParams) {
        for (String key : queryParams.keySet()) {
            String value = queryParams.get(key);
            if (value != null) {
                try {
                    String decodedValue = URLDecoder.decode(value, StandardCharsets.UTF_8.name());
                    queryParams.put(key, decodedValue);
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
