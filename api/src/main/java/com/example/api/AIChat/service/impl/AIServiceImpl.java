package com.example.api.AIChat.service.impl;

import com.example.common.deepseek.DeepSeekConfig;
import com.example.api.AIChat.dto.ChatRequest;
import com.example.api.AIChat.vo.ChatResponse;
import com.example.api.AIChat.service.AIService;
import com.example.common.enums.AIChatEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.List;

@Slf4j
@Service
public class AIServiceImpl implements AIService {

    @Resource
    private DeepSeekConfig config;

    @Resource
    @Qualifier("deepseekWebClient")
    private WebClient deepseekWebClient;

    @Override
    public ChatResponse generateJson(String prompt) {
        // 构建请求体
        ChatRequest request = ChatRequest.builder()
                .model(config.getModel())
                .messages(List.of(
                        ChatRequest.Message.builder().role(AIChatEnum.SYSTEM.getAIType()).content("你是一个友好、专业的AI助手。请用简洁清晰的语言回答用户问题。").build(),
                        ChatRequest.Message.builder().role(AIChatEnum.USER.getAIType()).content(prompt).build()
                ))
                .maxTokens(config.getMaxTokens())
                .temperature(config.getTemperature())
                .build();

        // 发送请求并返回完整响应
        ChatResponse response = deepseekWebClient.post()
                .uri(config.getChatEndpoint())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + config.getApiKey())
                .bodyValue(request)
                .retrieve()
                .bodyToMono(ChatResponse.class)
                .block();
        return response;
    }

    @Override
    public String generateMarkdown(String prompt) {
        // 构建请求体
        ChatRequest request = ChatRequest.builder()
                .model(config.getModel())
                .messages(List.of(
                        ChatRequest.Message.builder().role(AIChatEnum.SYSTEM.getAIType()).content("你是一个友好、专业的AI助手。请用简洁清晰的语言回答用户问题。").build(),
                        ChatRequest.Message.builder().role(AIChatEnum.USER.getAIType()).content(prompt).build()
                ))
                .maxTokens(config.getMaxTokens())
                .temperature(config.getTemperature())
                .build();

        // 发送请求并处理响应
        return deepseekWebClient.post()
                .uri(config.getChatEndpoint())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + config.getApiKey())
                .bodyValue(request)
                .retrieve()
                .bodyToMono(ChatResponse.class)
                .map(res -> res.getChoices().get(0).getMessage().getContent())
                .block();
    }
}