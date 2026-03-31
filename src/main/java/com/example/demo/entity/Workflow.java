package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * AI工作流实体
 * 
 * @author demo
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "ai_workflow")
public class Workflow {

    /**
     * 工作流ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 工作流名称
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * 工作流描述
     */
    @Column(name = "description", length = 500)
    private String description;

    /**
     * 创建者ID
     */
    @Column(name = "creator_id", nullable = false, length = 50)
    private String creatorId;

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
     * 工作流状态
     * draft: 草稿
     * published: 已发布
     */
    @Column(name = "status", nullable = false, length = 20)
    private String status;

    /**
     * 工作流节点列表，JSON格式
     */
    @Column(name = "nodes", columnDefinition = "TEXT")
    private String nodes;

    /**
     * 工作流边列表，JSON格式
     */
    @Column(name = "edges", columnDefinition = "TEXT")
    private String edges;
}
