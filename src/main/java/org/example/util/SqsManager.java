package org.example.util;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

public class SqsManager {
    private final SqsClient sqsClient;
    private final String queueUrl;

    public SqsManager(String queueUrl) {
        this.sqsClient = SqsClient.builder().build();
        this.queueUrl = queueUrl;
    }

    public boolean sendMessage(String messageBody) {
        SendMessageRequest request = SendMessageRequest.builder()
            .queueUrl(queueUrl)
            .messageBody(messageBody)
            .build();
        SendMessageResponse response = sqsClient.sendMessage(request);
        return response.sdkHttpResponse().isSuccessful();
    }

    public void close() {
        sqsClient.close();
    }
}
