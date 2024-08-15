package com.sharefable.api.transport.req;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sharefable.api.transport.GenerateTSDef;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@GenerateTSDef
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReqLlmOps {
  private String key;
  private Long ownerId;
  private Object ip;
  private Object metaClient;
}
