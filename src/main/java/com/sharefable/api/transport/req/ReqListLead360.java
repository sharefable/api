package com.sharefable.api.transport.req;

import com.sharefable.api.transport.GenerateTSDef;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@GenerateTSDef
public class ReqListLead360 {
  private List<ReqLead360> reqLead360;

}
