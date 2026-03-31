package com.example.demo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * AI聊天消息DTO
 * 
 * @author demo
 * @since 1.0.0
 */
// 使用Lombok注解自动生成Getter、Setter、构造方法、Builder等
@Data                // 生成 getter/setter、toString、equals、hashCode 方法
@NoArgsConstructor   // 生成无参构造方法
@AllArgsConstructor  // 生成全参构造方法
@Builder             // 生成Builder模式代码
public class ChatMessage {

    /**
     * 消息ID
     */
    private String id;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息角色（user/assistant）
     */
    private String role;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 会话ID
     */
    private String sessionId;
}