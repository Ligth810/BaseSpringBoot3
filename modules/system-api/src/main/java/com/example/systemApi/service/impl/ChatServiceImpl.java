package com.example.systemApi.service.impl;

import com.example.systemApi.bo.chat.ChatRequest;
import com.example.systemApi.service.ChatService;
import com.example.systemApi.vo.chat.ChatResponse;
import com.example.common.core.config.properties.DeepSeekProperties;
import com.example.common.core.enums.AIChatEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import java.util.List;

@Slf4j
@Service
public class ChatServiceImpl implements ChatService {

    @Resource
    private DeepSeekProperties deepSeekProperties;

    @Resource
    @Qualifier("deepseekWebClient")
    private WebClient deepseekWebClient;

    @Override
    public ChatResponse generateJson(String prompt) {
        // 构建请求体
        ChatRequest request = ChatRequest.builder()
                .model(deepSeekProperties.getModel())
                .messages(List.of(
                        ChatRequest.Message.builder().role(AIChatEnum.SYSTEM.getAIType()).content("你是一个友好、专业的AI助手。请用简洁清晰的语言回答用户问题。").build(),
                        ChatRequest.Message.builder().role(AIChatEnum.USER.getAIType()).content(prompt).build()
                ))
                .maxTokens(deepSeekProperties.getMaxTokens())
                .temperature(deepSeekProperties.getTemperature())
                .build();

        // 发送请求并返回完整响应
        ChatResponse response = deepseekWebClient.post()
                .uri(deepSeekProperties.getChatEndpoint())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + deepSeekProperties.getApiKey())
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
                .model(deepSeekProperties.getModel())
                .messages(List.of(
                        ChatRequest.Message.builder().role(AIChatEnum.SYSTEM.getAIType()).content("你是一个友好、专业的AI助手。请用简洁清晰的语言回答用户问题。").build(),
                        ChatRequest.Message.builder().role(AIChatEnum.USER.getAIType()).content(prompt).build()
                ))
                .maxTokens(deepSeekProperties.getMaxTokens())
                .temperature(deepSeekProperties.getTemperature())
                .build();

        // 发送请求并处理响应
        return deepseekWebClient.post()
                .uri(deepSeekProperties.getChatEndpoint())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + deepSeekProperties.getApiKey())
                .bodyValue(request)
                .retrieve()
                .bodyToMono(ChatResponse.class)
                .map(res -> res.getChoices().get(0).getMessage().getContent())
                .block();
    }

    @Override
    public Flux<String> generateStream(String prompt) {
        // 构建请求体
        ChatRequest request = ChatRequest.builder()
                .model(deepSeekProperties.getModel())
                .messages(List.of(
                        ChatRequest.Message.builder()
                                .role(AIChatEnum.SYSTEM.getAIType())
                                .content("你是一个友好、专业的AI助手。请用简洁清晰的语言回答用户问题。")
                                .build(),
                        ChatRequest.Message.builder()
                                .role(AIChatEnum.USER.getAIType())
                                .content(prompt)
                                .build()
                ))
                .maxTokens(deepSeekProperties.getMaxTokens())
                .temperature(deepSeekProperties.getTemperature())
                .stream(true)  // 启用流式
                .build();

        // 发送流式请求
        return deepseekWebClient.post()
                .uri(deepSeekProperties.getChatEndpoint())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + deepSeekProperties.getApiKey())
                .bodyValue(request)
                .retrieve()
                .bodyToFlux(String.class)  // 改为 Flux
                .doOnSubscribe(subscription -> log.info("开始流式响应"))
                .doOnError(error -> log.error("流式响应出错", error))
                .doOnComplete(() -> log.info("流式响应完成"));
    }
}