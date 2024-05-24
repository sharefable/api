package com.sharefable.api.common;

public record VanityDomainRecords(
  DomainRecordType recordType,
  String recordKey,
  String recordValue
) {
}
