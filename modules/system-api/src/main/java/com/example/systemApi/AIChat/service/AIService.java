package com.example.systemApi.AIChat.service;

import com.example.systemApi.AIChat.vo.ChatResponse;
import reactor.core.publisher.Flux;

public interface AIService {

    /**
     * @description 生成JSON格式的响应
     * @author 黄家力
     * @date 2026/3/23 下午10:04
     * @param prompt 提示词
     * @return  DeepSeekResponse
     */
    ChatResponse generateJson(String prompt);

    /**
     * @description 生成Markdown格式的响应
     * @author 黄家力
     * @date 2026/3/23 下午10:04
     * @param prompt 提示词
     * @return  String
     */
    String generateMarkdown(String prompt);

    /**
     * @description 流式生成响应
     * @author 黄家力
     * @date 2026/9/6
     * @param prompt 提示词
     * @return Flux<String> 流式响应
     */
    Flux<String> generateStream(String prompt);
}