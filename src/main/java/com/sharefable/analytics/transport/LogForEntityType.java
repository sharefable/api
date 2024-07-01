package com.sharefable.analytics.transport;

import com.fasterxml.jackson.annotation.JsonValue;
import com.sharefable.api.transport.GenerateTSDef;

@GenerateTSDef
public enum LogForEntityType {
  Tour(100),
  DemoHub(101);

  private final int prefixNo;

  LogForEntityType(int prefixNo) {
    this.prefixNo = prefixNo;
  }

  public static LogForEntityType valueOf(int prefixNo) {
    for (LogForEntityType type : values()) {
      if (type.prefixNo == prefixNo) {
        return type;
      }
    }
    throw new IllegalArgumentException("No enum constant with prefixNo: " + prefixNo);
  }

  @JsonValue
  public int toValue() {
    return this.prefixNo;
  }
}
    
