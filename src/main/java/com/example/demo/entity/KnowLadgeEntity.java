package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 知识总结（用户创作）数据库实体，与 {@link com.example.demo.dto.KnowLadgeReq} 字段对应。
 * 内置条目（sum-*）仍可由代码或配置维护，不必写入本表。
 *
 * @author demo
 * @since 1.0.0
 */
@Entity
@Table(
    name = "knowledge_summaries",
    indexes = {
        @Index(name = "idx_knowledge_summaries_user_id", columnList = "user_id")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KnowLadgeEntity {

    /**
     * 主键，与前端/接口约定一致（如 UUID 或 user- 前缀的字符串）
     */
    @Id
    @Column(name = "id", length = 64, nullable = false)
    private String id;

    /**
     * 所属用户；未登录场景可为空
     */
    @Column(name = "user_id")
    private Long userId;

    /**
     * 侧栏与卡片标题
     */
    @Column(name = "title", nullable = false, length = 255)
    private String title;

    /**
     * Markdown 正文
     */
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
