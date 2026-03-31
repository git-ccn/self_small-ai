package com.example.demo.service.impl;

import com.example.demo.config.AiConfig;
import com.example.demo.dto.ChatMessage;
import com.example.demo.dto.ChatRequest;
import com.example.demo.dto.ChatResponse;
import com.example.demo.service.AiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AI服务实现类
 * 
 * @author demo
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AiServiceImpl implements AiService {

    private final WebClient webClient;
    private final AiConfig aiConfig;
    private final ObjectMapper objectMapper;

    // 内存中存储聊天历史（生产环境建议使用数据库）
    private final Map<String, List<ChatMessage>> chatHistory = new ConcurrentHashMap<>();



    @Override
    public Flux<String> chatStream(ChatRequest request) {
        try {
            // 构建流式请求体
            Map<String, Object> requestBody = buildStreamRequestBody(request);
            log.info("处理流式聊天请求: sessionId={}, message={}", request.getSessionId(), request.getMessage());
            
            // 保存用户消息
            saveChatMessage(ChatMessage.builder()
                .id(UUID.randomUUID().toString())
                .content(request.getMessage())
                .role("user")
                .sessionId(request.getSessionId())
                .createdAt(LocalDateTime.now())
                .build());
            
            // 发送流式请求
            return webClient.post()
                .uri("/v1/chat/completions")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToFlux(String.class)
                .flatMap(chunk -> Flux.fromIterable(parseStreamChunk(chunk)))
                .doOnComplete(() -> {
                    log.info("流式响应完成: sessionId={}", request.getSessionId());
                })
                .onErrorResume(error -> {
                    log.error("流式聊天请求失败: {}", error.getMessage());
                    // 返回模拟流式响应
                    return Flux.just("抱歉，流式服务暂时不可用。", "请稍后重试。");
                });
        } catch (Exception e) {
            log.error("处理流式聊天请求异常: {}", e.getMessage(), e);
            return Flux.just("处理请求时发生异常: " + e.getMessage());
        }
    }

    @Override
    public Flux<String> summarize(String text) {
        String prompt = "请对以下文本进行总结，要求简洁明了，突出重点：\n\n" + text;
        
        ChatRequest request = ChatRequest.builder()
            .message(prompt)
            .sessionId("summarize-" + System.currentTimeMillis())
            .options(ChatRequest.ChatOptions.builder()
                .maxTokens(500)
                .temperature(0.3)
                .systemPrompt("你是一个专业的文本总结助手，擅长提取关键信息并进行简洁总结。请确保在流式返回时，单词之间包含正确的空格，避免拼接后单词连在一起。")
                .build())
            .build();

        return chatStream(request)
            .onErrorResume(error -> {
                log.error("文本总结失败: {}", error.getMessage());
                return Flux.just("总结失败，请稍后重试。");
            });
    }

    @Override
    public Flux<String> translate(String text, String targetLanguage) {
        String prompt = String.format("请将文本翻译成%s：%s", targetLanguage, text);
        
        ChatRequest request = ChatRequest.builder()
            .message(prompt)
            .sessionId("translate-" + System.currentTimeMillis())
            .options(ChatRequest.ChatOptions.builder()
                .maxTokens(1000)
                .temperature(0.1)
                .systemPrompt("你是一个专业的翻译助手，能够准确翻译各种语言的文本。请确保在流式返回时，单词之间包含正确的空格，避免拼接后单词连在一起。")
                .build())
            .build();

        return chatStream(request)
            .onErrorResume(error -> {
                log.error("文本翻译失败: {}", error.getMessage());
                return Flux.just("翻译失败，请稍后重试。");
            });
    }

    @Override
    public Flux<String> generateCode(String description, String language) {
        String prompt = String.format("请根据以下描述生成%s代码：\n\n%s\n\n要求：代码要完整、可运行，并添加必要的注释。", language, description);
        
        ChatRequest request = ChatRequest.builder()
            .message(prompt)
            .sessionId("codegen-" + System.currentTimeMillis())
            .options(ChatRequest.ChatOptions.builder()
                .maxTokens(2000)
                .temperature(0.2)
                .systemPrompt("你是一个专业的编程助手，能够生成高质量、可运行的代码。请确保在流式返回时，代码中的单词和符号之间包含正确的空格，避免拼接后出现格式错误。")
                .build())
            .build();

        return chatStream(request)
            .onErrorResume(error -> {
                log.error("代码生成失败: {}", error.getMessage());
                return Flux.just("代码生成失败，请稍后重试。");
            });
    }

    @Override
    public Flux<String> analyzeText(String text) {
        String prompt = "请对以下文本进行分析，包括情感分析、主题分析、关键词提取等：\n\n" + text;
        
        ChatRequest request = ChatRequest.builder()
            .message(prompt)
            .sessionId("analyze-" + System.currentTimeMillis())
            .options(ChatRequest.ChatOptions.builder()
                .maxTokens(800)
                .temperature(0.3)
                .systemPrompt("你是一个专业的文本分析助手，能够进行情感分析、主题分析、关键词提取等。请确保在流式返回时，单词之间包含正确的空格，避免拼接后单词连在一起。")
                .build())
            .build();

        return chatStream(request)
            .onErrorResume(error -> {
                log.error("文本分析失败: {}", error.getMessage());
                return Flux.just("文本分析失败，请稍后重试。");
            });
    }

    @Override
    public List<ChatMessage> getChatHistory(String sessionId) {
        return chatHistory.getOrDefault(sessionId, new ArrayList<>());
    }

    @Override
    public void saveChatMessage(ChatMessage message) {
        chatHistory.computeIfAbsent(message.getSessionId(), k -> new ArrayList<>()).add(message);
    }

    @Override
    public void clearChatHistory(String sessionId) {
        chatHistory.remove(sessionId);
    }

    /**
     * 构建流式请求体
     */
    private Map<String, Object> buildStreamRequestBody(ChatRequest request) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", aiConfig.getDeepSeekModel());
        requestBody.put("stream", true); // 设置为流式请求

        // 构建消息列表
        List<Map<String, String>> messages = new ArrayList<>();

        // 添加系统提示词
        if (request.getOptions() != null && request.getOptions().getSystemPrompt() != null) {
            messages.add(Map.of("role", "system", "content", request.getOptions().getSystemPrompt()));
        }

        // 添加历史消息
        if (request.getHistory() != null) {
            for (ChatMessage msg : request.getHistory()) {
                messages.add(Map.of("role", msg.getRole(), "content", msg.getContent()));
            }
        }

        // 添加当前用户消息
        messages.add(Map.of("role", "user", "content", request.getMessage()));

        requestBody.put("messages", messages);

        // 添加参数
        if (request.getOptions() != null) {
            if (request.getOptions().getMaxTokens() != null) {
                requestBody.put("max_tokens", request.getOptions().getMaxTokens());
            }
            if (request.getOptions().getTemperature() != null) {
                requestBody.put("temperature", request.getOptions().getTemperature());
            }
        }

        return requestBody;
    }

    /**
     * 解析流式响应块
     * @param chunk 响应块
     * @return 解析出的内容列表
     */
    private List<String> parseStreamChunk(String chunk) {
        List<String> contents = new ArrayList<>();
        
        try {
            // 处理SSE格式，提取data:后面的JSON内容
            String jsonContent = chunk;
            if (chunk.startsWith("data: ")) {
                jsonContent = chunk.substring(6).trim();
            }
            
            // 检查是否是结束标记
            if ("[DONE]".equals(jsonContent)) {
                return contents; // 流式结束，返回空列表
            }
            
            // 解析JSON
            JsonNode jsonNode = objectMapper.readTree(jsonContent);
            
            // 检查是否有错误
            if (jsonNode.has("error")) {
                String errorMessage = jsonNode.path("error").path("message").asText("未知错误");
                log.error("流式API返回错误: {}", errorMessage);
                return contents;
            }
            
            // 提取内容
            JsonNode choices = jsonNode.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                JsonNode delta = choices.get(0).path("delta");
                String content = delta.path("content").asText("");
                if (!content.isEmpty()) {
                    contents.add(content);
                }
            }
        } catch (Exception e) {
            log.error("解析流式响应块失败: {}", e.getMessage());
        }
        
        return contents;
    }


}
