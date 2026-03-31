package com.example.demo.controller;

import com.example.demo.dto.ChatRecord;
import com.example.demo.dto.ChatPracticeRequest;
import com.example.demo.service.ChatAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 聊天记录分析控制器
 * 
 * @author demo
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/chat-analysis")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", allowCredentials = "false")
public class ChatAnalysisController {

    private final ChatAnalysisService chatAnalysisService;

    /**
     * 上传聊天记录
     * 
     * @param request 聊天记录请求
     * @return 保存结果
     */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadChatRecord(@Valid @RequestBody ChatRecord request) {
        try {
            log.info("上传聊天记录: {}", request.getName());
            
            ChatRecord savedRecord = chatAnalysisService.saveChatRecord(request);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "聊天记录上传成功");
            response.put("data", savedRecord);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("上传聊天记录失败: {}", e.getMessage(), e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "上传失败: " + e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 分析聊天记录语气
     * 
     * @param id 聊天记录ID
     * @return 分析结果
     */
    @PostMapping("/analyze/{id}")
    public Mono<ResponseEntity<Map<String, Object>>> analyzeTone(@PathVariable String id) {
        try {
            ChatRecord chatRecord = chatAnalysisService.getChatRecord(id);
            if (chatRecord == null) {
                return Mono.just(ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "聊天记录不存在"
                )));
            }

            // 更新状态为分析中
            chatRecord.setStatus(ChatRecord.AnalysisStatus.ANALYZING);
            
            return chatAnalysisService.analyzeTone(chatRecord)
                .map(toneAnalysis -> {
                    chatRecord.setToneAnalysis(toneAnalysis);
                    chatRecord.setStatus(ChatRecord.AnalysisStatus.COMPLETED);
                    
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("message", "语气分析完成");
                    response.put("data", toneAnalysis);
                    
                    return ResponseEntity.ok(response);
                })
                .onErrorReturn(ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "语气分析失败"
                )));
                
        } catch (Exception e) {
            log.error("分析语气失败: {}", e.getMessage(), e);
            return Mono.just(ResponseEntity.status(500).body(Map.of(
                "success", false,
                "message", "分析失败: " + e.getMessage()
            )));
        }
    }

    /**
     * 生成模拟回复
     * 
     * @param request 练习请求
     * @return 模拟回复
     */
    @PostMapping("/practice")
    public Mono<ResponseEntity<Map<String, Object>>> generateSimulatedReply(@Valid @RequestBody ChatPracticeRequest request) {
        try {
            log.info("生成模拟回复: {}", request.getUserMessage());
            
            return chatAnalysisService.generateSimulatedReply(request)
                .map(reply -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("message", "生成模拟回复成功");
                    response.put("data", Map.of("reply", reply));
                    
                    return ResponseEntity.ok(response);
                })
                .onErrorReturn(ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "生成模拟回复失败"
                )));
                
        } catch (Exception e) {
            log.error("生成模拟回复失败: {}", e.getMessage(), e);
            return Mono.just(ResponseEntity.status(500).body(Map.of(
                "success", false,
                "message", "生成失败: " + e.getMessage()
            )));
        }
    }

    /**
     * 获取聊天记录列表
     * 
     * @return 聊天记录列表
     */
    @GetMapping("/records")
    public ResponseEntity<Map<String, Object>> getChatRecords() {
        try {
            List<ChatRecord> records = chatAnalysisService.getAllChatRecords();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取聊天记录成功");
            response.put("data", records);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取聊天记录失败: {}", e.getMessage(), e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取失败: " + e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 获取聊天记录详情
     * 
     * @param id 记录ID
     * @return 聊天记录详情
     */
    @GetMapping("/records/{id}")
    public ResponseEntity<Map<String, Object>> getChatRecord(@PathVariable String id) {
        try {
            ChatRecord record = chatAnalysisService.getChatRecord(id);
            if (record == null) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "聊天记录不存在"
                ));
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取聊天记录成功");
            response.put("data", record);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取聊天记录失败: {}", e.getMessage(), e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取失败: " + e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 删除聊天记录
     * 
     * @param id 记录ID
     * @return 删除结果
     */
    @DeleteMapping("/records/{id}")
    public ResponseEntity<Map<String, Object>> deleteChatRecord(@PathVariable String id) {
        try {
            chatAnalysisService.deleteChatRecord(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "删除聊天记录成功");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("删除聊天记录失败: {}", e.getMessage(), e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "删除失败: " + e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 解析聊天记录
     * 
     * @param request 解析请求
     * @return 解析结果
     */
    @PostMapping("/parse")
    public ResponseEntity<Map<String, Object>> parseChatContent(@RequestBody Map<String, String> request) {
        try {
            String content = request.get("content");
            String chatType = request.get("chatType");
            
            if (content == null || content.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "聊天记录内容不能为空"
                ));
            }
            
            List<com.example.demo.dto.AnalysisChatMessage> messages = chatAnalysisService.parseChatContent(content, chatType);
            Map<String, Object> statistics = chatAnalysisService.analyzeChatStatistics(messages);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "解析聊天记录成功");
            response.put("data", Map.of(
                "messages", messages,
                "statistics", statistics
            ));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("解析聊天记录失败: {}", e.getMessage(), e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "解析失败: " + e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 获取支持的消息类型
     * 
     * @return 支持的类型列表
     */
    @GetMapping("/supported-types")
    public ResponseEntity<Map<String, Object>> getSupportedTypes() {
        Map<String, Object> types = Map.of(
            "wechat", Map.of(
                "name", "微信",
                "description", "微信聊天记录",
                "format", "时间 发送者\n消息内容"
            ),
            "qq", Map.of(
                "name", "QQ",
                "description", "QQ聊天记录",
                "format", "时间 发送者\n消息内容"
            )
        );
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "获取支持的类型成功");
        response.put("data", types);
        
        return ResponseEntity.ok(response);
    }
}
