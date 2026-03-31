package com.example.demo.controller;

import com.example.demo.dto.ChatMessage;
import com.example.demo.dto.ChatRequest;
import com.example.demo.dto.ChatResponse;
import com.example.demo.service.AiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * AI控制器
 * 
 * @author demo
 * @since 1.0.0
 */
// 下面是一些注解的解释：
//
// @RestController
// 标记该类为REST风格的Controller，等同于@Controller和@ResponseBody的结合体，
// 这样返回的对象会自动序列化为JSON格式响应给前端。
//
// @RequestMapping("/api/ai")
// 指定该Controller中所有接口的基础访问路径为/api/ai，
// 例如后面的方法如果是"/summarize"，实际访问路径就是"/api/ai/summarize"。
//
// @RequiredArgsConstructor
// 来自lombok，用于自动为所有final字段生成构造方法，常用于依赖注入。
// 比如：private final AiService aiService; 会被自动通过构造方法注入。
//
// @Slf4j
// 来自lombok，自动为此类生成一个名为log的日志记录器，可以直接log.info(...)打印日志。
//
// @CrossOrigin(origins = "*", allowCredentials = "false")
// 配置跨域请求，origins = "*"表示允许所有来源的前端调用这个接口。
// allowCredentials = "false"表示不允许携带身份凭证（如cookies）。
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", allowCredentials = "false")
public class AiController {

    private final AiService aiService;


    /**
     * 文本总结（流式）
     * 
     * @param request 包含文本的请求
     * @return 流式总结结果
     */
    @PostMapping(value = "/summarize", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> summarize(@RequestBody Map<String, String> request) {
        String text = request.get("text");
        if (text == null || text.trim().isEmpty()) {
            return Flux.just("错误：文本内容不能为空");
        }

        return aiService.summarize(text);
    }

    /**
     * 文本翻译（流式）
     * 
     * @param request 翻译请求
     * @return 流式翻译结果
     */
    @PostMapping(value = "/translate", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> translate(@RequestBody Map<String, String> request) {
        String text = request.get("text");
        String targetLanguage = request.get("targetLanguage");
        
        if (text == null || text.trim().isEmpty()) {
            return Flux.just("错误：文本内容不能为空");
        }
        
        if (targetLanguage == null || targetLanguage.trim().isEmpty()) {
            targetLanguage = "英语";
        }

        return aiService.translate(text, targetLanguage);
    }

    /**
     * 代码生成（流式）
     * 
     * @param request 代码生成请求
     * @return 流式生成的代码
     */
    @PostMapping(value = "/generate-code", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> generateCode(@RequestBody Map<String, String> request) {
        String description = request.get("description");
        String language = request.get("language");
        
        if (description == null || description.trim().isEmpty()) {
            return Flux.just("错误：功能描述不能为空");
        }
        
        if (language == null || language.trim().isEmpty()) {
            language = "Java";
        }

        return aiService.generateCode(description, language);
    }

    /**
     * 文本分析（流式）
     * 
     * @param request 文本分析请求
     * @return 流式分析结果
     */
    @PostMapping(value = "/analyze", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> analyzeText(@RequestBody Map<String, String> request) {
        String text = request.get("text");
        if (text == null || text.trim().isEmpty()) {
            return Flux.just("错误：文本内容不能为空");
        }

        return aiService.analyzeText(text);
    }

    /**
     * 获取聊天历史
     * 
     * @param sessionId 会话ID
     * @return 聊天历史
     */
    @GetMapping("/history/{sessionId}")
    public ResponseEntity<Map<String, Object>> getChatHistory(@PathVariable String sessionId) {
        try {
            List<ChatMessage> history = aiService.getChatHistory(sessionId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "获取聊天历史成功",
                "data", history
            ));
        } catch (Exception e) {
            log.error("获取聊天历史失败: {}", e.getMessage());
            return ResponseEntity.status(500).body(Map.of(
                "success", false,
                "message", "获取聊天历史失败"
            ));
        }
    }

    /**
     * 清空聊天历史
     * 
     * @param sessionId 会话ID
     * @return 操作结果
     */
    @DeleteMapping("/history/{sessionId}")
    public ResponseEntity<Map<String, Object>> clearChatHistory(@PathVariable String sessionId) {
        try {
            aiService.clearChatHistory(sessionId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "清空聊天历史成功"
            ));
        } catch (Exception e) {
            log.error("清空聊天历史失败: {}", e.getMessage());
            return ResponseEntity.status(500).body(Map.of(
                "success", false,
                "message", "清空聊天历史失败"
            ));
        }
    }

    /**
     * 流式聊天接口
     * 
     * @param request 聊天请求
     * @return 流式响应
     */
    @PostMapping(value = "/chat-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@Valid @RequestBody ChatRequest request) {
        // 如果没有会话ID，生成一个
        if (request.getSessionId() == null || request.getSessionId().trim().isEmpty()) {
            request.setSessionId(UUID.randomUUID().toString());
        }

        // 获取聊天历史
        List<ChatMessage> history = aiService.getChatHistory(request.getSessionId());
        
        request.setHistory(history);
        log.info("会话ID: {}, 聊天历史: {}", request.getSessionId(), history);
        return aiService.chatStream(request); 
    }

    /**
     * 获取AI功能列表
     * 
     * @return 功能列表
     */
    @GetMapping("/features")
    public ResponseEntity<Map<String, Object>> getFeatures() {
        Map<String, Object> features = Map.of(
            "chat", Map.of(
                "name", "智能聊天",
                "description", "与AI进行自然语言对话",
                "enabled", true
            ),
            "chatStream", Map.of(
                "name", "流式聊天",
                "description", "AI实时流式响应",
                "enabled", true
            ),
            "summarize", Map.of(
                "name", "文本总结",
                "description", "自动总结长文本内容",
                "enabled", true
            ),
            "translate", Map.of(
                "name", "文本翻译",
                "description", "多语言文本翻译",
                "enabled", true
            ),
            "generateCode", Map.of(
                "name", "代码生成",
                "description", "根据描述生成代码",
                "enabled", true
            ),
            "analyze", Map.of(
                "name", "文本分析",
                "description", "情感分析、主题分析等",
                "enabled", true
            )
        );

        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "获取功能列表成功",
            "data", features
        ));
    }
}
