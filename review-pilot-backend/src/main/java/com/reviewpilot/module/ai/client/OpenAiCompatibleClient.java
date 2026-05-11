package com.reviewpilot.module.ai.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.reviewpilot.common.config.AiProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class OpenAiCompatibleClient implements AiClient {

    private final AiProperties properties;
    private final RestClient.Builder restClientBuilder;
    private final ObjectMapper objectMapper;

    public OpenAiCompatibleClient(AiProperties properties, RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        this.properties = properties;
        this.restClientBuilder = restClientBuilder;
        this.objectMapper = objectMapper;
    }

    @Override
    public String chat(String prompt) {
        if (!available()) {
            throw new IllegalStateException("AI API Key 未配置");
        }

        Map<String, Object> payload = Map.of(
                "model", properties.getModel(),
                "temperature", 0.4,
                "messages", List.of(
                        Map.of("role", "system", "content", "你是专业、克制、可靠的电商客服 AI 助手。"),
                        Map.of("role", "user", "content", prompt)
                )
        );

        String body = restClientBuilder.build()
                .post()
                .uri(properties.getBaseUrl() + "/v1/chat/completions")
                .header("Authorization", "Bearer " + properties.getApiKey())
                .header("Content-Type", "application/json")
                .body(payload)
                .retrieve()
                .body(String.class);

        try {
            JsonNode node = objectMapper.readTree(body);
            return node.path("choices").get(0).path("message").path("content").asText();
        } catch (Exception e) {
            log.warn("AI 响应解析失败：{}", body, e);
            throw new IllegalStateException("AI 响应解析失败");
        }
    }

    @Override
    public boolean available() {
        return StringUtils.hasText(properties.getApiKey())
                && StringUtils.hasText(properties.getBaseUrl())
                && StringUtils.hasText(properties.getModel());
    }
}
