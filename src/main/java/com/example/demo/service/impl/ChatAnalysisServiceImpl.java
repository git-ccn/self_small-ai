package com.example.demo.service.impl;

import com.example.demo.dto.ChatRecord;
import com.example.demo.dto.AnalysisChatMessage;
import com.example.demo.dto.ChatPracticeRequest;
import com.example.demo.entity.ChatRecordEntity;
import com.example.demo.repository.ChatRecordRepository;
import com.example.demo.service.ChatAnalysisService;
import com.example.demo.service.AiService;
import com.example.demo.service.ChatRecordConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 聊天记录分析服务实现类
 * 
 * @author demo
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChatAnalysisServiceImpl implements ChatAnalysisService {

    private final AiService aiService;
    private final ChatRecordRepository chatRecordRepository;
    private final ChatRecordConverter chatRecordConverter;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // 聊天记录解析正则表达式
    private static final Pattern WECHAT_PATTERN = Pattern.compile(
        "(\\d{4}-\\d{2}-\\d{2}\\s+\\d{2}:\\d{2}:\\d{2})\\s+(.+?)\\s*\\n(.+?)(?=\\n\\d{4}-\\d{2}-\\d{2}|$)", 
        Pattern.DOTALL
    );
    
    private static final Pattern QQ_PATTERN = Pattern.compile(
        "(\\d{4}/\\d{1,2}/\\d{1,2}\\s+\\d{1,2}:\\d{2}:\\d{2})\\s+(.+?)\\s*\\n(.+?)(?=\\n\\d{4}/\\d{1,2}/\\d{1,2}|$)", 
        Pattern.DOTALL
    );
    
    // 简单格式：发送者：消息内容（无时间戳）
    private static final Pattern SIMPLE_PATTERN = Pattern.compile(
        "([^：:]+)[：:]\\s*(.+?)(?=\\n[^：:]+[：:]|$)", 
        Pattern.DOTALL
    );

    @Override
    public List<AnalysisChatMessage> parseChatContent(String content, String chatType) {
        List<AnalysisChatMessage> messages = new ArrayList<>();
        
        try {
            // 首先尝试使用带时间戳的格式
            Pattern pattern = getPatternByType(chatType);
            Matcher matcher = pattern.matcher(content);
            
            if (matcher.find()) {
                // 重置匹配器到开始位置
                matcher.reset();
                while (matcher.find()) {
                    String timestampStr = matcher.group(1);
                    String sender = matcher.group(2).trim();
                    String messageContent = matcher.group(3).trim();
                    
                    LocalDateTime timestamp = parseTimestamp(timestampStr, chatType);
                    
                    AnalysisChatMessage message = AnalysisChatMessage.builder()
                        .id(UUID.randomUUID().toString())
                        .sender(sender)
                        .content(messageContent)
                        .timestamp(timestamp)
                        .messageType("text")
                        .length(messageContent.length())
                        .hasEmoji(containsEmoji(messageContent))
                        .hasPunctuation(containsPunctuation(messageContent))
                        .build();
                    
                    messages.add(message);
                }
                log.info("使用带时间戳格式解析聊天记录完成，共解析 {} 条消息", messages.size());
            } else {
                // 如果没有找到带时间戳的格式，尝试简单格式
                log.info("未找到带时间戳的格式，尝试解析简单格式");
                messages = parseSimpleFormat(content);
            }
            
        } catch (Exception e) {
            log.error("解析聊天记录失败: {}", e.getMessage(), e);
            // 如果解析失败，尝试简单格式作为备选
            try {
                messages = parseSimpleFormat(content);
            } catch (Exception ex) {
                log.error("简单格式解析也失败: {}", ex.getMessage(), ex);
            }
        }
        
        return messages;
    }

    @Override
    public Mono<ChatRecord.ToneAnalysis> analyzeTone(ChatRecord chatRecord) {
        try {
            // 更新状态为分析中
            chatRecord.setStatus(ChatRecord.AnalysisStatus.ANALYZING);
            updateChatRecord(chatRecord);
            
            List<AnalysisChatMessage> messages = parseChatContent(chatRecord.getContent(), chatRecord.getChatType());
            List<AnalysisChatMessage> targetMessages = extractTargetPersonMessages(messages, chatRecord.getTargetPerson());
            
            if (targetMessages.isEmpty()) {
                ChatRecord.ToneAnalysis defaultAnalysis = createDefaultToneAnalysis();
                chatRecord.setToneAnalysis(defaultAnalysis);
                chatRecord.setStatus(ChatRecord.AnalysisStatus.COMPLETED);
                updateChatRecord(chatRecord);
                return Mono.just(defaultAnalysis);
            }
            
            // 构建分析提示词
            String analysisPrompt = buildToneAnalysisPrompt(targetMessages, chatRecord.getTargetPerson());
            
            // 调用AI服务进行分析
            return aiService.chatStream(com.example.demo.dto.ChatRequest.builder()
                .message(analysisPrompt)
                .sessionId("tone-analysis-" + System.currentTimeMillis())
                .build())
            .collectList()
            .map(response -> {
                ChatRecord.ToneAnalysis analysis = parseToneAnalysisResponse(String.join("\n", response));
                chatRecord.setToneAnalysis(analysis);
                chatRecord.setStatus(ChatRecord.AnalysisStatus.COMPLETED);
                updateChatRecord(chatRecord);
                return analysis;
            })
            .onErrorResume(error -> {
                log.error("分析语气失败: {}", error.getMessage(), error);
                ChatRecord.ToneAnalysis defaultAnalysis = createDefaultToneAnalysis();
                chatRecord.setToneAnalysis(defaultAnalysis);
                chatRecord.setStatus(ChatRecord.AnalysisStatus.FAILED);
                updateChatRecord(chatRecord);
                return Mono.just(defaultAnalysis);
            });
            
        } catch (Exception e) {
            log.error("分析语气失败: {}", e.getMessage(), e);
            ChatRecord.ToneAnalysis defaultAnalysis = createDefaultToneAnalysis();
            chatRecord.setToneAnalysis(defaultAnalysis);
            chatRecord.setStatus(ChatRecord.AnalysisStatus.FAILED);
            updateChatRecord(chatRecord);
            return Mono.just(defaultAnalysis);
        }
    }

    @Override
    public Mono<String> generateSimulatedReply(ChatPracticeRequest request) {
        try {
            ChatRecord chatRecord = getChatRecord(request.getChatRecordId());
            if (chatRecord == null || chatRecord.getToneAnalysis() == null) {
                return Mono.just("抱歉，无法生成模拟回复，请先分析聊天记录。");
            }
            
            // 构建模拟回复提示词
            String practicePrompt = buildPracticePrompt(request, chatRecord);
            
            // 调用AI服务生成回复
            return aiService.chatStream(com.example.demo.dto.ChatRequest.builder()
                .message(practicePrompt)
                .sessionId("chat-practice-" + System.currentTimeMillis())
                .build())
            .collectList()
            .map(response -> String.join("\n", response))
            .onErrorReturn("抱歉，生成模拟回复失败，请稍后重试。");
            
        } catch (Exception e) {
            log.error("生成模拟回复失败: {}", e.getMessage(), e);
            return Mono.just("生成模拟回复失败，请稍后重试。");
        }
    }

    @Override
    @Transactional
    public ChatRecord saveChatRecord(ChatRecord chatRecord) {
        // 设置ID和时间戳
        if (chatRecord.getId() == null) {
            chatRecord.setId(UUID.randomUUID().toString());
        }
        LocalDateTime now = LocalDateTime.now();
        chatRecord.setCreatedAt(now);
        chatRecord.setUpdatedAt(now);
        chatRecord.setStatus(ChatRecord.AnalysisStatus.PENDING);
        
        // 转换为Entity并保存到数据库
        ChatRecordEntity entity = chatRecordConverter.toEntity(chatRecord);
        ChatRecordEntity savedEntity = chatRecordRepository.save(entity);
        
        log.info("保存聊天记录到数据库: {}", chatRecord.getName());
        
        // 转换回DTO并返回
        return chatRecordConverter.toDto(savedEntity);
    }

    @Override
    public ChatRecord getChatRecord(String id) {
        Optional<ChatRecordEntity> entity = chatRecordRepository.findById(id);
        return entity.map(chatRecordConverter::toDto).orElse(null);
    }

    @Override
    public List<ChatRecord> getAllChatRecords() {
        List<ChatRecordEntity> entities = chatRecordRepository.findAll();
        return entities.stream()
                .map(chatRecordConverter::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteChatRecord(String id) {
        chatRecordRepository.deleteById(id);
        log.info("从数据库删除聊天记录: {}", id);
    }

    @Override
    @Transactional
    public ChatRecord updateChatRecord(ChatRecord chatRecord) {
        chatRecord.setUpdatedAt(LocalDateTime.now());
        ChatRecordEntity entity = chatRecordConverter.toEntity(chatRecord);
        ChatRecordEntity savedEntity = chatRecordRepository.save(entity);
        log.info("更新聊天记录到数据库: {}", chatRecord.getName());
        return chatRecordConverter.toDto(savedEntity);
    }

    @Override
    public Map<String, Object> analyzeChatStatistics(List<AnalysisChatMessage> messages) {
        Map<String, Object> stats = new HashMap<>();
        
        // 基本统计
        stats.put("totalMessages", messages.size());
        stats.put("totalWords", messages.stream().mapToInt(m -> m.getContent().length()).sum());
        stats.put("averageMessageLength", messages.stream().mapToInt(m -> m.getContent().length()).average().orElse(0.0));
        
        // 发送者统计
        Map<String, Long> senderStats = messages.stream()
            .collect(Collectors.groupingBy(AnalysisChatMessage::getSender, Collectors.counting()));
        stats.put("senderStats", senderStats);
        
        // 表情符号统计
        long emojiCount = messages.stream().mapToLong(m -> m.getHasEmoji() ? 1 : 0).sum();
        stats.put("emojiUsageRate", (double) emojiCount / messages.size());
        
        // 时间分布
        Map<String, Long> hourStats = messages.stream()
            .collect(Collectors.groupingBy(m -> String.valueOf(m.getTimestamp().getHour()), Collectors.counting()));
        stats.put("hourDistribution", hourStats);
        
        return stats;
    }

    @Override
    public List<AnalysisChatMessage> extractTargetPersonMessages(List<AnalysisChatMessage> messages, String targetPerson) {
        return messages.stream()
            .filter(m -> m.getSender().equals(targetPerson))
            .collect(Collectors.toList());
    }

    // 私有辅助方法
    private Pattern getPatternByType(String chatType) {
        switch (chatType.toLowerCase()) {
            case "wechat":
            case "微信":
                return WECHAT_PATTERN;
            case "qq":
                return QQ_PATTERN;
            default:
                return WECHAT_PATTERN; // 默认使用微信格式
        }
    }
    
    /**
     * 解析简单格式的聊天记录（无时间戳）
     * 格式：发送者：消息内容
     */
    private List<AnalysisChatMessage> parseSimpleFormat(String content) {
        List<AnalysisChatMessage> messages = new ArrayList<>();
        
        try {
            Matcher matcher = SIMPLE_PATTERN.matcher(content);
            LocalDateTime currentTime = LocalDateTime.now();
            int messageIndex = 0;
            
            while (matcher.find()) {
                String sender = matcher.group(1).trim();
                String messageContent = matcher.group(2).trim();
                
                // 为简单格式生成递增的时间戳
                LocalDateTime timestamp = currentTime.plusMinutes(messageIndex);
                
                AnalysisChatMessage message = AnalysisChatMessage.builder()
                    .id(UUID.randomUUID().toString())
                    .sender(sender)
                    .content(messageContent)
                    .timestamp(timestamp)
                    .messageType("text")
                    .length(messageContent.length())
                    .hasEmoji(containsEmoji(messageContent))
                    .hasPunctuation(containsPunctuation(messageContent))
                    .build();
                
                messages.add(message);
                messageIndex++;
            }
            
            log.info("使用简单格式解析聊天记录完成，共解析 {} 条消息", messages.size());
            
        } catch (Exception e) {
            log.error("解析简单格式聊天记录失败: {}", e.getMessage(), e);
        }
        
        return messages;
    }

    private LocalDateTime parseTimestamp(String timestampStr, String chatType) {
        try {
            DateTimeFormatter formatter;
            if ("qq".equalsIgnoreCase(chatType)) {
                formatter = DateTimeFormatter.ofPattern("yyyy/M/d H:mm:ss");
            } else {
                formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            }
            return LocalDateTime.parse(timestampStr, formatter);
        } catch (Exception e) {
            log.warn("解析时间戳失败: {}", timestampStr);
            return LocalDateTime.now();
        }
    }

    private boolean containsEmoji(String text) {
        // 使用更简单的方法检测表情符号
        // 检测常见的表情符号模式：[表情]、😀等
        return text.contains("[") && text.contains("]") || 
               text.matches(".*[😀-🙏🌀-🗿🚀-🛿🇀-🇿⚀-⛿].*");
    }

    private boolean containsPunctuation(String text) {
        return text.matches(".*[。！？，、；：\"\"''（）【】《》].*");
    }

    private String buildToneAnalysisPrompt(List<AnalysisChatMessage> messages, String targetPerson) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请分析以下聊天记录中").append(targetPerson).append("的语气特征：\n\n");
        
        // 添加消息样本（最多20条）
        messages.stream().limit(20).forEach(msg -> {
            prompt.append("[").append(msg.getTimestamp().format(DateTimeFormatter.ofPattern("MM-dd HH:mm"))).append("] ");
            prompt.append(msg.getSender()).append(": ").append(msg.getContent()).append("\n");
        });
        
        prompt.append("\n请从以下维度分析").append(targetPerson).append("的语气特征：\n");
        prompt.append("1. 语气特征（如：温和、直接、幽默、严肃等）\n");
        prompt.append("2. 常用词汇和表达习惯\n");
        prompt.append("3. 表情符号使用习惯\n");
        prompt.append("4. 语言风格（如：正式、随意、口语化等）\n");
        prompt.append("5. 回复习惯（如：回复速度、回复长度等）\n");
        prompt.append("6. 性格特征（如：开朗、内向、理性、感性等）\n");
        prompt.append("7. 分析置信度（0-1之间）\n");
        prompt.append("8. 详细分析总结（请使用Markdown格式，包含标题、列表、强调等）\n\n");
        prompt.append("请严格按照以下JSON格式返回分析结果：\n");
        prompt.append("{\n");
        prompt.append("  \"toneCharacteristics\": [\"特征1\", \"特征2\", \"特征3\"],\n");
        prompt.append("  \"commonWordsAndExpressions\": [\"词汇1\", \"词汇2\", \"词汇3\"],\n");
        prompt.append("  \"emojiUsage\": \"表情符号使用描述\",\n");
        prompt.append("  \"languageStyle\": \"语言风格描述\",\n");
        prompt.append("  \"replyHabits\": \"回复习惯描述\",\n");
        prompt.append("  \"personalityTraits\": [\"性格1\", \"性格2\", \"性格3\"],\n");
        prompt.append("  \"confidenceLevel\": 0.85,\n");
        prompt.append("  \"detailedAnalysis\": \"## 详细分析\\n\\n### 子标题\\n- 分析内容\"\n");
        prompt.append("}");
        
        return prompt.toString();
    }

    private String buildPracticePrompt(ChatPracticeRequest request, ChatRecord chatRecord) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请模拟").append(chatRecord.getTargetPerson()).append("的语气回复以下消息：\n\n");
        
        // 添加上下文历史对话
        if (request.getContextMessages() != null && !request.getContextMessages().isEmpty()) {
            List<AnalysisChatMessage> contextMessages = filterAndSortContextMessages(request.getContextMessages());
            
            prompt.append("=== 对话历史 ===\n");
            // 限制上下文消息数量，避免提示词过长
            int maxContextMessages = 10;
            int startIndex = Math.max(0, contextMessages.size() - maxContextMessages);
            
            for (int i = startIndex; i < contextMessages.size(); i++) {
                AnalysisChatMessage msg = contextMessages.get(i);
                String sender = msg.getIsTargetPerson() ? chatRecord.getTargetPerson() : "用户";
                prompt.append(sender).append(": ").append(msg.getContent()).append("\n");
            }
            prompt.append("\n");
        }
        
        // 添加当前用户消息
        prompt.append("=== 当前消息 ===\n");
        prompt.append("用户: ").append(request.getUserMessage()).append("\n\n");
        
        // 添加语气特征
        ChatRecord.ToneAnalysis tone = chatRecord.getToneAnalysis();
        prompt.append("=== 语气特征 ===\n");
        prompt.append("- 语气：").append(tone.getTone()).append("\n");
        prompt.append("- 语言风格：").append(tone.getLanguageStyle()).append("\n");
        prompt.append("- 回复习惯：").append(tone.getReplyHabit()).append("\n");
        if (tone.getCommonWords() != null && !tone.getCommonWords().isEmpty()) {
            prompt.append("- 常用词汇：").append(String.join("、", tone.getCommonWords())).append("\n");
        }
        if (tone.getCommonEmojis() != null && !tone.getCommonEmojis().isEmpty()) {
            prompt.append("- 常用表情：").append(String.join("、", tone.getCommonEmojis())).append("\n");
        }
        
        prompt.append("\n请根据以上对话历史和语气特征，生成一个自然、连贯的回复，保持").append(chatRecord.getTargetPerson()).append("的说话风格。");
        
        return prompt.toString();
    }
    

    /**
     * 过滤和排序上下文消息，保留最相关的对话历史
     */
    private List<AnalysisChatMessage> filterAndSortContextMessages(List<AnalysisChatMessage> contextMessages) {
        if (contextMessages == null || contextMessages.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 按时间排序（最新的在前）
        List<AnalysisChatMessage> sortedMessages = contextMessages.stream()
            .filter(msg -> msg.getContent() != null && !msg.getContent().trim().isEmpty())
            .sorted((msg1, msg2) -> {
                if (msg1.getTimestamp() == null && msg2.getTimestamp() == null) return 0;
                if (msg1.getTimestamp() == null) return 1;
                if (msg2.getTimestamp() == null) return -1;
                return msg2.getTimestamp().compareTo(msg1.getTimestamp()); // 降序，最新的在前
            })
            .collect(Collectors.toList());
        
        // 智能过滤：保留有意义的对话
        List<AnalysisChatMessage> filteredMessages = new ArrayList<>();
        for (AnalysisChatMessage msg : sortedMessages) {
            String content = msg.getContent().trim();
            
            // 过滤掉太短的消息（可能是表情符号或简单回复）
            if (content.length() < 2) continue;
            
            // 过滤掉纯表情符号消息（除非是目标人物的特色表情）
            if (isOnlyEmoji(content) && !msg.getIsTargetPerson()) continue;
            
            // 保留重要消息类型
            if (isImportantMessage(content, msg)) {
                filteredMessages.add(msg);
            }
        }
        
        // 确保有足够的对话轮次（至少包含目标人物的回复）
        List<AnalysisChatMessage> result = new ArrayList<>();
        boolean hasTargetPersonMessage = false;
        
        for (AnalysisChatMessage msg : filteredMessages) {
            result.add(msg);
            if (msg.getIsTargetPerson()) {
                hasTargetPersonMessage = true;
            }
            
            // 如果已经有足够的消息且包含目标人物回复，可以停止
            if (result.size() >= 8 && hasTargetPersonMessage) {
                break;
            }
        }
        
        // 如果过滤后消息太少，补充一些原始消息
        if (result.size() < 3) {
            for (AnalysisChatMessage msg : sortedMessages) {
                if (!result.contains(msg) && result.size() < 6) {
                    result.add(msg);
                }
            }
        }
        
        // 按时间重新排序（最旧的在前，保持对话顺序）
        return result.stream()
            .sorted((msg1, msg2) -> {
                if (msg1.getTimestamp() == null && msg2.getTimestamp() == null) return 0;
                if (msg1.getTimestamp() == null) return -1;
                if (msg2.getTimestamp() == null) return 1;
                return msg1.getTimestamp().compareTo(msg2.getTimestamp()); // 升序，最旧的在前
            })
            .collect(Collectors.toList());
    }
    
    /**
     * 判断消息是否只包含表情符号
     */
    private boolean isOnlyEmoji(String content) {
        // 简单的表情符号检测
        return content.matches("^[\\p{So}\\p{Cn}\\u{1F600}-\\u{1F64F}\\u{1F300}-\\u{1F5FF}\\u{1F680}-\\u{1F6FF}\\u{1F1E0}-\\u{1F1FF}\\u{2600}-\\u{26FF}\\u{2700}-\\u{27BF}\\s\\[\\u4e00-\\u9fa5\\]]+$");
    }
    
    /**
     * 判断是否为重要消息
     */
    private boolean isImportantMessage(String content, AnalysisChatMessage msg) {
        // 目标人物的消息总是重要的
        if (msg.getIsTargetPerson()) return true;
        
        // 包含问号的消息（问题）
        if (content.contains("？") || content.contains("?")) return true;
        
        // 包含感叹号的消息（情感表达）
        if (content.contains("！") || content.contains("!")) return true;
        
        // 较长的消息（可能包含重要信息）
        if (content.length() > 10) return true;
        
        // 包含关键词的消息
        String[] keywords = {"什么", "怎么", "为什么", "哪里", "什么时候", "谁", "如何", "可以", "需要", "想要", "觉得", "认为"};
        for (String keyword : keywords) {
            if (content.contains(keyword)) return true;
        }
        
        return false;
    }
    

    private ChatRecord.ToneAnalysis parseToneAnalysisResponse(String response) {
        try {
            log.info("AI 返回的原始响应: {}", response);
            
            // 首先尝试使用 Jackson 解析 JSON
            try {
                JsonNode jsonNode = objectMapper.readTree(response);
                
                return ChatRecord.ToneAnalysis.builder()
                    .tone(extractFirstToneCharacteristic(jsonNode))
                    .commonWords(extractStringList(jsonNode, "commonWordsAndExpressions"))
                    .commonEmojis(extractEmojiList(jsonNode))
                    .languageStyle(extractString(jsonNode, "languageStyle", "未知"))
                    .replyHabit(extractString(jsonNode, "replyHabits", "未知"))
                    .confidence(extractDouble(jsonNode, "confidenceLevel", 0.0))
                    .detailedAnalysis(extractString(jsonNode, "detailedAnalysis", createSampleMarkdownAnalysis()))
                    .build();
            } catch (Exception jsonException) {
                log.warn("Jackson JSON 解析失败，尝试使用正则表达式解析: {}", jsonException.getMessage());
                
                // 降级到正则表达式解析
                return ChatRecord.ToneAnalysis.builder()
                    .tone(extractFirstToneCharacteristicLegacy(response))
                    .commonWords(extractListField(response, "commonWordsAndExpressions", new ArrayList<>()))
                    .commonEmojis(extractEmojiListLegacy(response))
                    .languageStyle(extractField(response, "languageStyle", "未知"))
                    .replyHabit(extractField(response, "replyHabits", "未知"))
                    .confidence(extractDoubleField(response, "confidenceLevel", 0.0))
                    .detailedAnalysis(extractField(response, "detailedAnalysis", createSampleMarkdownAnalysis()))
                    .build();
            }
        } catch (Exception e) {
            log.error("解析语气分析结果失败: {}", e.getMessage(), e);
            return createDefaultToneAnalysis();
        }
    }

    /**
     * 使用 Jackson 从 JsonNode 中提取字符串字段
     */
    private String extractString(JsonNode jsonNode, String fieldName, String defaultValue) {
        try {
            JsonNode fieldNode = jsonNode.get(fieldName);
            if (fieldNode != null && !fieldNode.isNull()) {
                return fieldNode.asText();
            }
        } catch (Exception e) {
            log.warn("提取字符串字段 {} 失败: {}", fieldName, e.getMessage());
        }
        return defaultValue;
    }
    
    /**
     * 使用 Jackson 从 JsonNode 中提取字符串列表
     */
    private List<String> extractStringList(JsonNode jsonNode, String fieldName) {
        try {
            JsonNode fieldNode = jsonNode.get(fieldName);
            if (fieldNode != null && fieldNode.isArray()) {
                List<String> result = new ArrayList<>();
                for (JsonNode item : fieldNode) {
                    if (item.isTextual()) {
                        result.add(item.asText());
                    }
                }
                return result;
            }
        } catch (Exception e) {
            log.warn("提取字符串列表字段 {} 失败: {}", fieldName, e.getMessage());
        }
        return new ArrayList<>();
    }
    
    /**
     * 使用 Jackson 从 JsonNode 中提取数字字段
     */
    private Double extractDouble(JsonNode jsonNode, String fieldName, Double defaultValue) {
        try {
            JsonNode fieldNode = jsonNode.get(fieldName);
            if (fieldNode != null && fieldNode.isNumber()) {
                return fieldNode.asDouble();
            }
        } catch (Exception e) {
            log.warn("提取数字字段 {} 失败: {}", fieldName, e.getMessage());
        }
        return defaultValue;
    }
    
    /**
     * 从语气特征列表中提取第一个作为主要语气
     */
    private String extractFirstToneCharacteristic(JsonNode jsonNode) {
        List<String> characteristics = extractStringList(jsonNode, "toneCharacteristics");
        if (!characteristics.isEmpty()) {
            return characteristics.get(0);
        }
        return "未知";
    }
    
    /**
     * 从表情符号使用描述中提取表情符号列表
     */
    private List<String> extractEmojiList(JsonNode jsonNode) {
        String emojiUsage = extractString(jsonNode, "emojiUsage", "");
        List<String> emojis = new ArrayList<>();
        
        // 表情符号映射
        Map<String, String> emojiMap = new HashMap<>();
        emojiMap.put("[捂脸]", "🤭");
        emojiMap.put("[破涕为笑]", "😂");
        emojiMap.put("[笑哭]", "😂");
        emojiMap.put("[微笑]", "😊");
        emojiMap.put("[点赞]", "👍");
        emojiMap.put("[思考]", "🤔");
        emojiMap.put("[惊讶]", "😮");
        emojiMap.put("[无奈]", "😅");
        emojiMap.put("【捂脸】", "🤭");
        emojiMap.put("【破涕为笑】", "😂");
        emojiMap.put("【笑哭】", "😂");
        emojiMap.put("【微笑】", "😊");
        emojiMap.put("【点赞】", "👍");
        emojiMap.put("【思考】", "🤔");
        emojiMap.put("【惊讶】", "😮");
        emojiMap.put("【无奈】", "😅");
        
        // 从描述中提取表情符号
        for (Map.Entry<String, String> entry : emojiMap.entrySet()) {
            if (emojiUsage.contains(entry.getKey())) {
                emojis.add(entry.getValue());
            }
        }
        
        // 直接提取 Unicode 表情符号
        if (emojiUsage.contains("😊")) emojis.add("😊");
        if (emojiUsage.contains("👍")) emojis.add("👍");
        if (emojiUsage.contains("😂")) emojis.add("😂");
        if (emojiUsage.contains("😭")) emojis.add("😭");
        if (emojiUsage.contains("🤔")) emojis.add("🤔");
        if (emojiUsage.contains("😮")) emojis.add("😮");
        if (emojiUsage.contains("😅")) emojis.add("😅");
        if (emojiUsage.contains("🤭")) emojis.add("🤭");
        
        // 去重
        return emojis.stream().distinct().collect(Collectors.toList());
    }

    /**
     * 从响应中提取字符串字段（备用方法，使用正则表达式）
     */
    private String extractField(String response, String fieldName, String defaultValue) {
        try {
            // 优化的字符串匹配提取，支持转义字符和换行
            // 匹配: "fieldName": "value" 或 "fieldName": "value with \"escaped\" quotes"
            String pattern = "\"" + java.util.regex.Pattern.quote(fieldName) + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"";
            java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern, java.util.regex.Pattern.DOTALL);
            java.util.regex.Matcher m = p.matcher(response);
            if (m.find()) {
                String value = m.group(1);
                // 处理转义字符
                return value.replace("\\\"", "\"").replace("\\\\", "\\").replace("\\n", "\n").replace("\\r", "\r").replace("\\t", "\t");
            }
        } catch (Exception e) {
            log.warn("提取字段 {} 失败: {}", fieldName, e.getMessage());
        }
        return defaultValue;
    }
    
    /**
     * 从响应中提取列表字段
     */
    private List<String> extractListField(String response, String fieldName, List<String> defaultValue) {
        try {
            // 优化的列表匹配提取，支持嵌套引号和转义字符
            String pattern = "\"" + java.util.regex.Pattern.quote(fieldName) + "\"\\s*:\\s*\\[(.*?)\\]";
            java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern, java.util.regex.Pattern.DOTALL);
            java.util.regex.Matcher m = p.matcher(response);
            if (m.find()) {
                String listContent = m.group(1).trim();
                if (listContent.isEmpty()) {
                    return new ArrayList<>();
                }
                
                List<String> result = new ArrayList<>();
                // 使用更智能的分割方法，考虑引号内的逗号
                java.util.regex.Pattern itemPattern = java.util.regex.Pattern.compile("\"((?:[^\"\\\\]|\\\\.)*)\"");
                java.util.regex.Matcher itemMatcher = itemPattern.matcher(listContent);
                
                while (itemMatcher.find()) {
                    String item = itemMatcher.group(1);
                    // 处理转义字符
                    item = item.replace("\\\"", "\"").replace("\\\\", "\\").replace("\\n", "\n").replace("\\r", "\r").replace("\\t", "\t");
                    if (!item.isEmpty()) {
                        result.add(item);
                    }
                }
                
                // 如果没有找到引号包围的项目，尝试简单分割（向后兼容）
                if (result.isEmpty()) {
                    String[] items = listContent.split(",");
                    for (String item : items) {
                        String cleanItem = item.trim().replaceAll("^\"|\"$", "");
                        if (!cleanItem.isEmpty()) {
                            result.add(cleanItem);
                        }
                    }
                }
                
                return result;
            }
        } catch (Exception e) {
            log.warn("提取列表字段 {} 失败: {}", fieldName, e.getMessage());
        }
        return defaultValue;
    }
    
    /**
     * 从响应中提取数字字段
     */
    private Double extractDoubleField(String response, String fieldName, Double defaultValue) {
        try {
            // 优化的数字匹配，支持科学计数法、负数、小数点等
            String pattern = "\"" + java.util.regex.Pattern.quote(fieldName) + "\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?(?:[eE][+-]?\\d+)?)";
            java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher m = p.matcher(response);
            if (m.find()) {
                return Double.parseDouble(m.group(1));
            }
        } catch (Exception e) {
            log.warn("提取数字字段 {} 失败: {}", fieldName, e.getMessage());
        }
        return defaultValue;
    }
    
    /**
     * 从语气特征列表中提取第一个作为主要语气（降级方法）
     */
    private String extractFirstToneCharacteristicLegacy(String response) {
        List<String> characteristics = extractListField(response, "toneCharacteristics", new ArrayList<>());
        if (!characteristics.isEmpty()) {
            return characteristics.get(0);
        }
        return "未知";
    }
    
    /**
     * 从表情符号使用描述中提取表情符号列表（降级方法）
     */
    private List<String> extractEmojiListLegacy(String response) {
        String emojiUsage = extractField(response, "emojiUsage", "");
        List<String> emojis = new ArrayList<>();
        
        // 表情符号映射
        Map<String, String> emojiMap = new HashMap<>();
        emojiMap.put("[捂脸]", "🤭");
        emojiMap.put("[破涕为笑]", "😂");
        emojiMap.put("[笑哭]", "😂");
        emojiMap.put("[微笑]", "😊");
        emojiMap.put("[点赞]", "👍");
        emojiMap.put("[思考]", "🤔");
        emojiMap.put("[惊讶]", "😮");
        emojiMap.put("[无奈]", "😅");
        emojiMap.put("【捂脸】", "🤭");
        emojiMap.put("【破涕为笑】", "😂");
        emojiMap.put("【笑哭】", "😂");
        emojiMap.put("【微笑】", "😊");
        emojiMap.put("【点赞】", "👍");
        emojiMap.put("【思考】", "🤔");
        emojiMap.put("【惊讶】", "😮");
        emojiMap.put("【无奈】", "😅");
        
        // 从描述中提取表情符号
        for (Map.Entry<String, String> entry : emojiMap.entrySet()) {
            if (emojiUsage.contains(entry.getKey())) {
                emojis.add(entry.getValue());
            }
        }
        
        // 直接提取 Unicode 表情符号
        if (emojiUsage.contains("😊")) emojis.add("😊");
        if (emojiUsage.contains("👍")) emojis.add("👍");
        if (emojiUsage.contains("😂")) emojis.add("😂");
        if (emojiUsage.contains("😭")) emojis.add("😭");
        if (emojiUsage.contains("🤔")) emojis.add("🤔");
        if (emojiUsage.contains("😮")) emojis.add("😮");
        if (emojiUsage.contains("😅")) emojis.add("😅");
        if (emojiUsage.contains("🤭")) emojis.add("🤭");
        
        // 去重
        return emojis.stream().distinct().collect(Collectors.toList());
    }

    private ChatRecord.ToneAnalysis createDefaultToneAnalysis() {
        return ChatRecord.ToneAnalysis.builder()
            .tone("未知")
            .commonWords(new ArrayList<>())
            .commonEmojis(new ArrayList<>())
            .languageStyle("未知")
            .replyHabit("未知")
            .confidence(0.0)
            .detailedAnalysis(createSampleMarkdownAnalysis())
            .build();
    }
    
    /**
     * 创建示例的 Markdown 分析结果
     */
    private String createSampleMarkdownAnalysis() {
        return """
            # 语气特征分析报告
            
            ## 📊 总体评价
            
            基于聊天记录的分析，该用户的语气特征如下：
            
            ## 🎯 核心特征
            
            ### 语气特点
            - **温和友善**：表达方式较为温和，很少使用激烈的言辞
            - **直接坦诚**：回答问题直接，不绕弯子
            - **略带幽默**：偶尔使用轻松的表达方式
            
            ### 语言风格
            - **口语化程度**：⭐⭐⭐⭐☆ (4/5)
            - **正式程度**：⭐⭐☆☆☆ (2/5)
            - **情感表达**：⭐⭐⭐☆☆ (3/5)
            
            ## 📝 表达习惯
            
            ### 常用词汇
            - 经常使用 "是的"、"好的"、"嗯嗯" 等确认性词汇
            - 喜欢用 "哈哈" 表达轻松情绪
            - 常用 "确实"、"没办法" 等表达认同
            
            ### 表情符号使用
            - 偏好使用 `[捂脸]`、`[破涕为笑]` 等文字表情
            - 使用频率：中等
            - 主要表达：无奈、轻松、幽默
            
            ## 💬 回复模式
            
            ### 回复特点
            1. **回复长度**：中等偏短，通常1-2句话
            2. **回复速度**：较快，经常连续回复
            3. **话题转换**：自然流畅
            
            ### 对话风格
            - 善于倾听和回应
            - 会主动询问对方情况
            - 表达关心和同理心
            
            ## 🧠 性格分析
            
            ### 性格特征
            - **外向程度**：⭐⭐⭐⭐☆ (4/5) - 善于主动交流
            - **理性程度**：⭐⭐⭐☆☆ (3/5) - 既有理性思考也有感性表达
            - **开放程度**：⭐⭐⭐⭐☆ (4/5) - 愿意分享个人经历
            - **情绪稳定性**：⭐⭐⭐⭐☆ (4/5) - 情绪表达较为稳定
            
            ### 性格类型推测
            > **可能性格类型**：**ESFP** (表演者型)
            > 
            > - **外向**：喜欢与人交流，主动分享
            > - **感性**：重视情感体验，表达真实感受
            > - **灵活**：适应性强，话题转换自然
            > - **热情**：对生活充满热情，积极乐观
            
            ### 性格优势
            - ✅ **社交能力强**：善于与人建立联系
            - ✅ **情感丰富**：能够理解和表达复杂情感
            - ✅ **适应性强**：能够快速适应不同话题
            - ✅ **真诚坦率**：表达真实，不虚伪做作
            
            ### 性格特点
            - 🎭 **表达直接**：不拐弯抹角，有什么说什么
            - 🤝 **善于倾听**：会主动关心对方情况
            - 😊 **乐观积极**：即使遇到困难也能保持乐观
            - 💭 **思考深入**：对问题有自己的见解和思考
            
            ## 🔍 深度分析
            
            ### 沟通优势
            - ✅ 表达清晰直接
            - ✅ 善于倾听
            - ✅ 情感表达适中
            - ✅ 话题引导能力强
            
            ### 改进建议
            - 💡 可以适当增加表情符号的使用
            - 💡 可以尝试更丰富的词汇表达
            - 💡 可以适当延长回复长度，增加深度
            
            ### 相处建议
            - 🤝 **沟通方式**：直接坦诚的交流方式
            - 💬 **话题选择**：生活经历、情感分享类话题
            - ⏰ **交流节奏**：可以快速连续交流
            - 🎯 **关注点**：重视情感共鸣和真实体验
            
            ---
            
            *分析基于有限样本，仅供参考*
            """;
    }
}
