package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 聊天记录数据库实体类
 * 
 * @author demo
 * @since 1.0.0
 */
/**
 * 聊天记录数据库实体类（JPA实体配置与Lombok自动生成方法）
 */
@Entity // 标记为JPA实体，映射到数据库表
@Table(name = "chat_records") // 指定表名为chat_records
@Data // Lombok注解，自动生成getter/setter、toString、equals、hashCode等方法
@Builder // Lombok注解，开启建造者模式
@NoArgsConstructor // Lombok注解，生成无参构造方法
@AllArgsConstructor // Lombok注解，生成全参构造方法
public class ChatRecordEntity {

    /**
     * 记录ID
     */
    @Id
    @Column(name = "id", length = 36)
    private String id;

    /**
     * 聊天记录名称
     */
    @Column(name = "name", nullable = false, length = 255)
    private String name;

    /**
     * 目标分析人物
     */
    @Column(name = "target_person", nullable = false, length = 100)
    private String targetPerson;

    /**
     * 聊天类型（wechat, qq, simple）
     */
    @Column(name = "chat_type", nullable = false, length = 20)
    private String chatType;

    /**
     * 聊天记录内容
     */
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    /**
     * 分析状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AnalysisStatus status;

    /**
     * 语气分析结果（JSON格式存储）
     */
    @Column(name = "tone_analysis", columnDefinition = "TEXT")
    private String toneAnalysisJson;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at", nullable = false)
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
     * 判断是否已完成分析
     */
    public boolean isAnalysisCompleted() {
        return status == AnalysisStatus.COMPLETED && toneAnalysisJson != null && !toneAnalysisJson.trim().isEmpty();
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
