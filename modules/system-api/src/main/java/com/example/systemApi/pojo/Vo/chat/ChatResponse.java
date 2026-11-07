package com.example.systemApi.pojo.Vo.chat;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

@Data
@Schema(description = "DeepSeek对话响应")
public class ChatResponse {

    @Schema(description = "响应ID")
    private String id;

    @Schema(description = "响应类型")
    private String object;

    @Schema(description = "创建时间戳")
    private Long created;

    @Schema(description = "系统指纹")
    @JsonProperty("system_fingerprint")
    private String systemFingerprint;

    @Schema(description = "模型名称")
    private String model;

    @Schema(description = "选择列表")
    private List<Choice> choices;

    @Schema(description = "使用统计")
    private Usage usage;

    @Data
    public static class Choice {

        @Schema(description = "索引")
        private Integer index;

        @Schema(description = "消息")
        private Message message;

        @Schema(description = "完成原因")
        @JsonProperty("finish_reason")
        private String finishReason;
    }

    @Data
    public static class Usage {

        @Schema(description = "提示词Tokens")
        @JsonProperty("prompt_tokens")
        private Integer promptTokens;

        @Schema(description = "完成Tokens")
        @JsonProperty("completion_tokens")
        private Integer completionTokens;

        @Schema(description = "总Tokens")
        @JsonProperty("total_tokens")
        private Integer totalTokens;

        @Schema(description = "提示词缓存命中Tokens")
        @JsonProperty("prompt_cache_hit_tokens")
        private Integer promptCacheHitTokens;

        @Schema(description = "提示词缓存未命中Tokens")
        @JsonProperty("prompt_cache_miss_tokens")
        private Integer promptCacheMissTokens;
    }

    @Data
    public static class Message {

        @Schema(description = "角色")
        private String role;

        @Schema(description = "内容")
        private String content;
    }
}