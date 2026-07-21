package com.example.api.AIChat.service.impl;

import com.example.common.deepseek.DeepSeekConfig;
import com.example.api.AIChat.dto.ChatRequest;
import com.example.api.AIChat.vo.ChatResponse;
import com.example.api.AIChat.service.AIService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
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
    private WebClient webClient;

    @Override
    public ChatResponse generateJson(String prompt) {
        // 构建请求体
        ChatRequest request = ChatRequest.builder()
                .model("deepseek-chat")
                .messages(List.of(
                        ChatRequest.Message.builder().role("user").content(prompt).build()
                ))
                .temperature(0.7)
                .build();

        // 发送请求并返回完整响应
        ChatResponse response = webClient.post()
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
                .model("deepseek-chat")
                .messages(List.of(
                        ChatRequest.Message.builder().role("user").content(prompt).build()
                ))
                .temperature(0.7)
                .build();

        // 发送请求并处理响应
        return webClient.post()
                .uri(config.getChatEndpoint())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + config.getApiKey())
                .bodyValue(request)
                .retrieve()
                .bodyToMono(ChatResponse.class)
                .map(res -> res.getChoices().get(0).getMessage().getContent())
                .block();
    }
}