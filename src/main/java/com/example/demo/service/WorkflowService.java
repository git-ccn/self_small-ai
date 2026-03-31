package com.example.demo.service;

import com.example.demo.entity.Workflow;
import com.example.demo.entity.WorkflowExecution;
import com.example.demo.dto.WorkflowRequest;
import com.example.demo.dto.WorkflowExecutionRequest;

import java.util.List;

/**
 * AI工作流服务接口
 * 
 * @author demo
 * @since 1.0.0
 */
public interface WorkflowService {

    /**
     * 创建工作流
     * 
     * @param request 工作流创建请求
     * @return 创建的工作流
     */
    Workflow createWorkflow(WorkflowRequest request);

    /**
     * 更新工作流
     * 
     * @param id 工作流ID
     * @param request 工作流更新请求
     * @return 更新后的工作流
     */
    Workflow updateWorkflow(String id, WorkflowRequest request);

    /**
     * 删除工作流
     * 
     * @param id 工作流ID
     */
    void deleteWorkflow(String id);

    /**
     * 获取工作流详情
     * 
     * @param id 工作流ID
     * @return 工作流详情
     */
    Workflow getWorkflow(String id);

    /**
     * 获取工作流列表
     * 
     * @param creatorId 创建者ID
     * @return 工作流列表
     */
    List<Workflow> getWorkflows(String creatorId);

    /**
     * 执行工作流
     * 
     * @param id 工作流ID
     * @param request 工作流执行请求
     * @return 执行记录
     */
    WorkflowExecution executeWorkflow(String id, WorkflowExecutionRequest request);

    /**
     * 获取工作流执行记录
     * 
     * @param workflowId 工作流ID
     * @return 执行记录列表
     */
    List<WorkflowExecution> getWorkflowExecutions(String workflowId);

    /**
     * 获取执行记录详情
     * 
     * @param executionId 执行记录ID
     * @return 执行记录详情
     */
    WorkflowExecution getWorkflowExecution(String executionId);
}
