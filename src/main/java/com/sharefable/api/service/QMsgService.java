package com.sharefable.api.service;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.MessageAttributeValue;
import com.amazonaws.services.sqs.model.SendMessageRequest;
import com.amazonaws.services.sqs.model.SendMessageResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sharefable.api.common.MapSerializable;
import com.sharefable.api.config.SQSConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class QMsgService {
  private static final ObjectMapper mapper = new ObjectMapper();

  private final SQSConfig config;
  private final AmazonSQS sqsClient;

  @Autowired
  public QMsgService(SQSConfig config, AmazonSQS sqsClient) {
    this.config = config;
    this.sqsClient = sqsClient;
  }

  private SendMessageRequest getProducibleMsg(String key, Map<String, String> payload) {
    SendMessageRequest sendMessageRequest = new SendMessageRequest()
      .withQueueUrl(config.getQUrl())
      .withMessageBody(key);

    Map<String, MessageAttributeValue> msgAttrs = new HashMap<>();
    for (Map.Entry<String, String> entry : payload.entrySet()) {
      msgAttrs.put(entry.getKey(),
        new MessageAttributeValue().withStringValue(entry.getValue()).withDataType("String"));
    }
    return sendMessageRequest.withMessageAttributes(msgAttrs);
  }

  // legacy
  public void sendSqsMessage(String key, Map<String, String> payload) {
    SendMessageRequest msgReq = getProducibleMsg(key, payload);
    SendMessageResult sendMessageResult = sqsClient.sendMessage(msgReq);
    log.debug("Message {} posted in sqs", sendMessageResult.getMessageId());
  }

  public void sendSqsMessage(Map<String, Object> msg, int retryCount, int maxRetry) throws JsonProcessingException {
    String msgJson = mapper.writeValueAsString(msg);

    SendMessageRequest sendMessageRequest = new SendMessageRequest()
      .withQueueUrl(config.getQUrl())
      .withMessageBody(msgJson);

    Map<String, MessageAttributeValue> msgAttrs = new HashMap<>(2);
    msgAttrs.put("retryCount",
      new MessageAttributeValue().withStringValue(Integer.toString(retryCount)).withDataType("Number"));
    msgAttrs.put("maxRetry",
      new MessageAttributeValue().withStringValue(Integer.toString(maxRetry)).withDataType("Number"));
    sendMessageRequest.withMessageAttributes(msgAttrs);

    SendMessageResult sendMessageResult = sqsClient.sendMessage(sendMessageRequest);
    log.debug("Message {} with id {} posted in sqs", msgJson, sendMessageResult.getMessageId());
  }

  public void sendSqsMessage(String key, MapSerializable payload) {
    sendSqsMessage(key, payload.toMap());
  }
}
