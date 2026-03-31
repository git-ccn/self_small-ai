package com.example.demo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

/**
 * 聊天练习请求DTO
 * 
 * @author demo
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatPracticeRequest {

    /**
     * 聊天记录ID
     */
    @NotBlank(message = "聊天记录ID不能为空")
    private String chatRecordId;

    /**
     * 用户消息
     */
    @NotBlank(message = "用户消息不能为空")
    private String userMessage;

    /**
     * 练习模式
     */
    private PracticeMode mode;

    /**
     * 练习模式枚举
     */
    public enum PracticeMode {
        CASUAL,     // 日常聊天
        FORMAL,     // 正式对话
        EMOTIONAL,  // 情感交流
        BUSINESS    // 商务沟通
    }

    /**
     * 上下文消息
     */
    private List<AnalysisChatMessage> contextMessages;

    /**
     * 练习设置
     */
    private PracticeSettings settings;

    /**
     * 练习设置
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PracticeSettings {
        /**
         * 回复长度偏好
         */
        private String replyLength;

        /**
         * 语气强度
         */
        private Double toneIntensity;

        /**
         * 是否包含表情符号
         */
        private Boolean includeEmojis;

        /**
         * 是否包含方言
         */
        private Boolean includeDialect;
    }
}
