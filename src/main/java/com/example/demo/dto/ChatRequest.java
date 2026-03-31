package com.example.demo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 聊天请求DTO
 * 
 * @author demo
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatRequest {

    /**
     * 用户消息
     */
    @NotBlank(message = "用户消息不能为空")
    private String message;

    /**
     * 会话ID
     */
    private String sessionId;

    /**
     * 消息历史
     */
    private List<ChatMessage> history;

    /**
     * 模型参数
     */
    private ChatOptions options;

    /**
     * 聊天选项
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ChatOptions {
        /**
         * 最大令牌数
         */
        private Integer maxTokens;

        /**
         * 温度参数
         */
        private Double temperature;

        /**
         * 是否流式响应
         */
        private Boolean stream;

        /**
         * 系统提示词
         */
        private String systemPrompt;
    }
}
