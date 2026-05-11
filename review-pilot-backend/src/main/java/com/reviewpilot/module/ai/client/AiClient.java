package com.reviewpilot.module.ai.client;

public interface AiClient {

    String chat(String prompt);

    boolean available();
}
