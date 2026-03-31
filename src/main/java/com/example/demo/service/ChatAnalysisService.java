package com.example.demo.service;

import com.example.demo.dto.ChatRecord;
import com.example.demo.dto.AnalysisChatMessage;
import com.example.demo.dto.ChatPracticeRequest;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * 聊天记录分析服务接口
 * 
 * @author demo
 * @since 1.0.0
 */
public interface ChatAnalysisService {

    /**
     * 解析聊天记录
     * 
     * @param content 聊天记录内容
     * @param chatType 聊天类型
     * @return 解析后的消息列表
     */
    List<AnalysisChatMessage> parseChatContent(String content, String chatType);

    /**
     * 分析聊天记录语气
     * 
     * @param chatRecord 聊天记录
     * @return 语气分析结果
     */
    Mono<ChatRecord.ToneAnalysis> analyzeTone(ChatRecord chatRecord);

    /**
     * 生成模拟回复
     * 
     * @param request 练习请求
     * @return 模拟回复
     */
    Mono<String> generateSimulatedReply(ChatPracticeRequest request);

    /**
     * 保存聊天记录
     * 
     * @param chatRecord 聊天记录
     * @return 保存结果
     */
    ChatRecord saveChatRecord(ChatRecord chatRecord);

    /**
     * 获取聊天记录
     * 
     * @param id 记录ID
     * @return 聊天记录
     */
    ChatRecord getChatRecord(String id);

    /**
     * 获取所有聊天记录
     * 
     * @return 聊天记录列表
     */
    List<ChatRecord> getAllChatRecords();

    /**
     * 删除聊天记录
     * 
     * @param id 记录ID
     */
    void deleteChatRecord(String id);

    /**
     * 更新聊天记录
     * 
     * @param chatRecord 聊天记录
     * @return 更新结果
     */
    ChatRecord updateChatRecord(ChatRecord chatRecord);

    /**
     * 分析聊天统计信息
     * 
     * @param messages 消息列表
     * @return 统计信息
     */
    Map<String, Object> analyzeChatStatistics(List<AnalysisChatMessage> messages);

    /**
     * 提取目标人物消息
     * 
     * @param messages 所有消息
     * @param targetPerson 目标人物
     * @return 目标人物消息
     */
    List<AnalysisChatMessage> extractTargetPersonMessages(List<AnalysisChatMessage> messages, String targetPerson);
}
