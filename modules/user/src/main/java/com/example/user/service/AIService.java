package com.example.user.service;

import com.example.user.pojo.vo.deepseek.DeepSeekResponse;

public interface AIService {

    /**
     * @description 生成JSON格式的响应
     * @author 黄家力
     * @date 2026/3/23 下午10:04
     * @param prompt 提示词
     * @return  DeepSeekResponse
     */
    DeepSeekResponse generateJson(String prompt);

    /**
     * @description 生成Markdown格式的响应
     * @author 黄家力
     * @date 2026/3/23 下午10:04
     * @param prompt 提示词
     * @return  String
     */
    String generateMarkdown(String prompt);
}