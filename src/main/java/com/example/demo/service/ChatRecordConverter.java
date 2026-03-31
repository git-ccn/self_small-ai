package com.example.demo.service;

import com.example.demo.dto.ChatRecord;
import com.example.demo.entity.ChatRecordEntity;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 聊天记录转换器
 * 用于在 DTO 和 Entity 之间进行转换
 * 
 * @author demo
 * @since 1.0.0
 */
@Component
@Slf4j
public class ChatRecordConverter {

    private final ObjectMapper objectMapper;

    public ChatRecordConverter() {
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 将 Entity 转换为 DTO
     */
    public ChatRecord toDto(ChatRecordEntity entity) {
        if (entity == null) {
            return null;
        }

        ChatRecord.ToneAnalysis toneAnalysis = null;
        if (entity.getToneAnalysisJson() != null && !entity.getToneAnalysisJson().trim().isEmpty()) {
            try {
                toneAnalysis = objectMapper.readValue(entity.getToneAnalysisJson(), ChatRecord.ToneAnalysis.class);
            } catch (JsonProcessingException e) {
                log.warn("解析语气分析JSON失败: {}", e.getMessage());
            }
        }

        return ChatRecord.builder()
                .id(entity.getId())
                .name(entity.getName())
                .targetPerson(entity.getTargetPerson())
                .chatType(entity.getChatType())
                .content(entity.getContent())
                .status(convertStatus(entity.getStatus()))
                .toneAnalysis(toneAnalysis)
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    /**
     * 将 DTO 转换为 Entity
     */
    public ChatRecordEntity toEntity(ChatRecord dto) {
        if (dto == null) {
            return null;
        }

        String toneAnalysisJson = null;
        if (dto.getToneAnalysis() != null) {
            try {
                toneAnalysisJson = objectMapper.writeValueAsString(dto.getToneAnalysis());
            } catch (JsonProcessingException e) {
                log.warn("序列化语气分析为JSON失败: {}", e.getMessage());
            }
        }

        return ChatRecordEntity.builder()
                .id(dto.getId())
                .name(dto.getName())
                .targetPerson(dto.getTargetPerson())
                .chatType(dto.getChatType())
                .content(dto.getContent())
                .status(convertStatus(dto.getStatus()))
                .toneAnalysisJson(toneAnalysisJson)
                .createdAt(dto.getCreatedAt())
                .updatedAt(dto.getUpdatedAt())
                .build();
    }

    /**
     * 转换分析状态枚举
     */
    private ChatRecord.AnalysisStatus convertStatus(ChatRecordEntity.AnalysisStatus entityStatus) {
        if (entityStatus == null) {
            return null;
        }
        switch (entityStatus) {
            case PENDING:
                return ChatRecord.AnalysisStatus.PENDING;
            case ANALYZING:
                return ChatRecord.AnalysisStatus.ANALYZING;
            case COMPLETED:
                return ChatRecord.AnalysisStatus.COMPLETED;
            case FAILED:
                return ChatRecord.AnalysisStatus.FAILED;
            default:
                return ChatRecord.AnalysisStatus.PENDING;
        }
    }

    /**
     * 转换分析状态枚举（反向）
     */
    private ChatRecordEntity.AnalysisStatus convertStatus(ChatRecord.AnalysisStatus dtoStatus) {
        if (dtoStatus == null) {
            return ChatRecordEntity.AnalysisStatus.PENDING;
        }
        switch (dtoStatus) {
            case PENDING:
                return ChatRecordEntity.AnalysisStatus.PENDING;
            case ANALYZING:
                return ChatRecordEntity.AnalysisStatus.ANALYZING;
            case COMPLETED:
                return ChatRecordEntity.AnalysisStatus.COMPLETED;
            case FAILED:
                return ChatRecordEntity.AnalysisStatus.FAILED;
            default:
                return ChatRecordEntity.AnalysisStatus.PENDING;
        }
    }
}
