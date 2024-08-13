package com.sharefable.api.common;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;


public class LlmTrigger {
  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Base implements MapSerializable {
    @JsonIgnore
    private final ObjectMapper objectMapper = new ObjectMapper();
    private JobBase data;

    @Override
    public Map<String, String> toMap() {
      Map<String, Object> objectMap = objectMapper.convertValue(this, new TypeReference<>() {
      });
      Map<String, String> stringMap = new HashMap<>();

      objectMap.forEach((key, value) -> {
        if (value != null) {
          stringMap.put(key, value.toString());
        } else {
          stringMap.put(key, "null");
        }
      });

      return stringMap;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class JobBase {
      private Job job;

      @Data
      @NoArgsConstructor
      @AllArgsConstructor
      public static class Job {
        private Long id;
      }
    }
  }
}
