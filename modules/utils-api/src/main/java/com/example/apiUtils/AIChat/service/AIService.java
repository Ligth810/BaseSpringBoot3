package com.example.apiUtils.AIChat.service;

import com.example.apiUtils.AIChat.vo.ChatResponse;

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
}