package com.example.demo.service;

import com.example.demo.dto.ChatMessage;
import com.example.demo.dto.ChatRequest;
import com.example.demo.dto.ChatResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * AI服务接口
 * 
 * @author demo
 * @since 1.0.0
 */
public interface AiService {

    /**
     * 流式聊天
     * 
     * @param request 聊天请求
     * @return 流式响应
     */
    Flux<String> chatStream(ChatRequest request);

    /**
     * 文本总结
     * 
     * @param text 待总结的文本
     * @return 流式总结结果
     */
    Flux<String> summarize(String text);

    /**
     * 文本翻译
     * 
     * @param text 待翻译的文本
     * @param targetLanguage 目标语言
     * @return 流式翻译结果
     */
    Flux<String> translate(String text, String targetLanguage);

    /**
     * 代码生成
     * 
     * @param description 功能描述
     * @param language 编程语言
     * @return 流式生成的代码
     */
    Flux<String> generateCode(String description, String language);

    /**
     * 文本分析
     * 
     * @param text 待分析的文本
     * @return 流式分析结果
     */
    Flux<String> analyzeText(String text);

    /**
     * 获取聊天历史
     * 
     * @param sessionId 会话ID
     * @return 聊天历史
     */
    List<ChatMessage> getChatHistory(String sessionId);

    /**
     * 保存聊天消息
     * 
     * @param message 聊天消息
     */
    void saveChatMessage(ChatMessage message);

    /**
     * 清空聊天历史
     * 
     * @param sessionId 会话ID
     */
    void clearChatHistory(String sessionId);
}
