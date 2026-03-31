package com.example.demo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

/**
 * AI工作流创建/更新请求DTO
 * 
 * @author demo
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowRequest {

    /**
     * 工作流名称
     */
    private String name;

    /**
     * 工作流描述
     */
    private String description;

    /**
     * 工作流节点列表，JSON格式
     */
    private String nodes;

    /**
     * 工作流边列表，JSON格式
     */
    private String edges;

    /**
     * 工作流状态
     * draft: 草稿
     * published: 已发布
     */
    private String status;

    /**
     * 创建者ID
     */
    private String creatorId;
}
