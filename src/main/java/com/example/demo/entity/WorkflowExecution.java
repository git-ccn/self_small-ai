package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * AI工作流执行记录实体
 * 
 * @author demo
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "ai_workflow_execution")
public class WorkflowExecution {

    /**
     * 执行记录ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 工作流ID
     */
    @Column(name = "workflow_id", nullable = false, length = 50)
    private String workflowId;

    /**
     * 执行状态
     * running: 运行中
     * completed: 已完成
     * failed: 失败
     */
    @Column(name = "status", nullable = false, length = 20)
    private String status;

    /**
     * 执行结果，JSON格式
     */
    @Column(name = "result", columnDefinition = "TEXT")
    private String result;

    /**
     * 错误信息
     */
    @Column(name = "error_message", length = 500)
    private String errorMessage;

    /**
     * 开始时间
     */
    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    /**
     * 结束时间
     */
    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    /**
     * 执行用户ID
     */
    @Column(name = "executor_id", nullable = false, length = 50)
    private String executorId;
}
