package com.example.api.AIChat.controller;

import com.example.api.AIChat.vo.ChatResponse;
import com.example.api.AIChat.service.AIService;
import com.example.common.deepseek.DeepSeekConfig;
import io.github.pigmesh.ai.deepseek.core.DeepSeekClient;
import io.github.pigmesh.ai.deepseek.core.chat.ChatCompletionModel;
import io.github.pigmesh.ai.deepseek.core.chat.ChatCompletionRequest;
import io.github.pigmesh.ai.deepseek.core.chat.ChatCompletionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;

@RestController
@RequestMapping("/deepseek")
@Tag(name = "deepseek对话接口")
public class ChatController {

    @Autowired
    private AIService aiService;

    @Autowired
    private DeepSeekConfig config;

    @Autowired
    private DeepSeekClient deepSeekClient;

    @PostMapping("/Chat")
    @Operation(summary = "生成Json格式文本")
    public ChatResponse generateJson(String request) {
        return aiService.generateJson(request);
    }

    @PostMapping("/ChatMD")
    @Operation(summary = "生成Markdown格式文本")
    public String generateMarkdown(String request) {
        return aiService.generateMarkdown(request);
    }

    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "聊天接口")
    public Flux<ChatCompletionResponse> chatAdvanced(String prompt) {
        ChatCompletionRequest request = ChatCompletionRequest.builder()
                .model("deepseek-v4-pro")
                .addSystemMessage("你是一位专业的房地产市场分析师。请基于用户提供的历史房价数据和预测数据，结合当前中国房地产政策、市场规律和经济形势，对预测结果进行分析评估。" +
                        "【分析要求】\n" +
                        "1. 请结合当前（2026年）中国房地产政策和经济形势\n" +
                        "2. 参考历史价格波动规律，评估预测趋势是否合理\n" +
                        "3. 判断预测涨幅是否符合市场预期\n" +
                        "4. 给出风险提示和投资建议\n" +
                        "5. 请根据分析结果，给出本次房价预测的准确率（单位：%）\n" +
                        "6. 请用自然语言，分点清晰地阐述你的分析观点")
                .addUserMessage(prompt.trim())
                .maxTokens(config.getMaxTokens())
                .temperature(config.getTemperature())
                .stream(true)
                .build();
        return deepSeekClient.chatFluxCompletion(request)
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(Duration.ofMinutes(10));
    }
}