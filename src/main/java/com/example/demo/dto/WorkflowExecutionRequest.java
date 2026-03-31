package com.example.demo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

/**
 * AI工作流执行请求DTO
 * 
 * @author demo
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowExecutionRequest {

    /**
     * 执行参数，JSON格式
     */
    private String parameters;

    /**
     * 执行用户ID
     */
    private String executorId;
}
