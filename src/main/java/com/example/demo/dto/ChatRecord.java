package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 聊天记录数据传输对象
 * 
 * @author demo
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRecord {

    /**
     * 记录ID
     */
    private String id;

    /**
     * 聊天记录名称
     */
    @NotBlank(message = "聊天记录名称不能为空")
    private String name;

    /**
     * 目标分析人物
     */
    @NotBlank(message = "目标分析人物不能为空")
    private String targetPerson;

    /**
     * 聊天类型（wechat, qq, simple）
     */
    @NotBlank(message = "聊天类型不能为空")
    private String chatType;

    /**
     * 聊天记录内容
     */
    @NotBlank(message = "聊天记录内容不能为空")
    private String content;

    /**
     * 分析状态
     */
    @Builder.Default
    private AnalysisStatus status = AnalysisStatus.PENDING;

    /**
     * 语气分析结果
     */
    private ToneAnalysis toneAnalysis;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 分析状态枚举
     */
    public enum AnalysisStatus {
        PENDING("待分析"),
        ANALYZING("分析中"),
        COMPLETED("已完成"),
        FAILED("分析失败");

        private final String description;

        AnalysisStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 语气分析结果内部类
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ToneAnalysis {

        /**
         * 主要语气特征
         */
        private String tone;

        /**
         * 常用词汇和表达
         */
        @Builder.Default
        private List<String> commonWords = List.of();

        /**
         * 常用表情符号
         */
        @Builder.Default
        private List<String> commonEmojis = List.of();

        /**
         * 语言风格
         */
        private String languageStyle;

        /**
         * 回复习惯
         */
        private String replyHabit;

        /**
         * 置信度（0.0-1.0）
         */
        @Builder.Default
        private Double confidence = 0.0;

        /**
         * 详细分析（Markdown格式）
         */
        private String detailedAnalysis;

        /**
         * 分析时间
         */
        private LocalDateTime analyzedAt;

        /**
         * 获取置信度百分比
         */
        public String getConfidencePercentage() {
            return String.format("%.1f%%", confidence * 100);
        }

        /**
         * 判断是否有分析结果
         */
        public boolean hasAnalysis() {
            return tone != null && !tone.trim().isEmpty();
        }

        /**
         * 获取常用词汇的字符串表示
         */
        @JsonIgnore
        public String getCommonWordsString() {
            return commonWords != null ? String.join("、", commonWords) : "";
        }

        /**
         * 获取常用表情符号的字符串表示
         */
        @JsonIgnore
        public String getCommonEmojisString() {
            return commonEmojis != null ? String.join("", commonEmojis) : "";
        }
    }

    /**
     * 判断是否已完成分析
     */
    public boolean isAnalysisCompleted() {
        return status == AnalysisStatus.COMPLETED && toneAnalysis != null && toneAnalysis.hasAnalysis();
    }

    /**
     * 判断是否正在分析
     */
    public boolean isAnalyzing() {
        return status == AnalysisStatus.ANALYZING;
    }

    /**
     * 判断分析是否失败
     */
    public boolean isAnalysisFailed() {
        return status == AnalysisStatus.FAILED;
    }

    /**
     * 获取状态描述
     */
    public String getStatusDescription() {
        return status != null ? status.getDescription() : "未知";
    }

    /**
     * 获取聊天类型描述
     */
    public String getChatTypeDescription() {
        switch (chatType) {
            case "wechat":
                return "微信聊天";
            case "qq":
                return "QQ聊天";
            case "simple":
                return "简单格式";
            default:
                return "未知类型";
        }
    }

    /**
     * 获取创建时间格式化字符串
     */
    public String getCreatedAtString() {
        return createdAt != null ? createdAt.toString() : "";
    }

    /**
     * 获取更新时间格式化字符串
     */
    public String getUpdatedAtString() {
        return updatedAt != null ? updatedAt.toString() : "";
    }
}
