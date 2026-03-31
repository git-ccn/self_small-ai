package com.example.demo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 分析聊天消息DTO
 * 
 * @author demo
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalysisChatMessage {

    /**
     * 消息ID
     */
    private String id;

    /**
     * 发送者
     */
    private String sender;

    /**
     * 接收者
     */
    private String receiver;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息时间
     */
    private LocalDateTime timestamp;

    /**
     * 消息类型（文本、图片、语音等）
     */
    private String messageType;

    /**
     * 是否为目标人物发送
     */
    private Boolean isTargetPerson;

    /**
     * 消息长度
     */
    private Integer length;

    /**
     * 是否包含表情符号
     */
    private Boolean hasEmoji;

    /**
     * 是否包含标点符号
     */
    private Boolean hasPunctuation;
}