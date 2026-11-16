package com.example.common.core.config.properties;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "deepseek")
@Schema(description = "DeepSeek 配置")
public class DeepSeekProperties {

    @Schema(description = "DeepSeek API Key")
    private String apiKey;

    @Schema(description = "DeepSeek API Base URL")
    private String baseUrl;

    @Schema(description = "DeepSeek 模型")
    private String model;

    @Schema(description = "DeepSeek 聊天接口")
    private String chatEndpoint;

    @Schema(description = "DeepSeek 最大Tokens")
    private Integer maxTokens;

    @Schema(description = "DeepSeek 采样温度")
    private Double temperature;
}