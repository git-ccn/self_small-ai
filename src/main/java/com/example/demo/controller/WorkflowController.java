package com.example.demo.controller;

import com.example.demo.entity.Workflow;
import com.example.demo.entity.WorkflowExecution;
import com.example.demo.service.WorkflowService;
import com.example.demo.dto.WorkflowRequest;
import com.example.demo.dto.WorkflowExecutionRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AI工作流控制器
 * 
 * @author demo
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/workflow")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", allowCredentials = "false")
public class WorkflowController {

    private final WorkflowService workflowService;

    /**
     * 创建工作流
     * 
     * @param request 工作流创建请求
     * @return 创建的工作流
     */
    @PostMapping
    public ResponseEntity<Workflow> createWorkflow(@RequestBody WorkflowRequest request) {
        Workflow workflow = workflowService.createWorkflow(request);
        return ResponseEntity.ok(workflow);
    }

    /**
     * 更新工作流
     * 
     * @param id 工作流ID
     * @param request 工作流更新请求
     * @return 更新后的工作流
     */
    @PutMapping("/{id}")
    public ResponseEntity<Workflow> updateWorkflow(@PathVariable String id, @RequestBody WorkflowRequest request) {
        Workflow workflow = workflowService.updateWorkflow(id, request);
        return ResponseEntity.ok(workflow);
    }

    /**
     * 删除工作流
     * 
     * @param id 工作流ID
     * @return 成功响应
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkflow(@PathVariable String id) {
        workflowService.deleteWorkflow(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * 获取工作流详情
     * 
     * @param id 工作流ID
     * @return 工作流详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Workflow> getWorkflow(@PathVariable String id) {
        Workflow workflow = workflowService.getWorkflow(id);
        return ResponseEntity.ok(workflow);
    }

    /**
     * 获取工作流列表
     * 
     * @param creatorId 创建者ID
     * @return 工作流列表
     */
    @GetMapping
    public ResponseEntity<List<Workflow>> getWorkflows(@RequestParam String creatorId) {
        List<Workflow> workflows = workflowService.getWorkflows(creatorId);
        return ResponseEntity.ok(workflows);
    }

    /**
     * 执行工作流
     * 
     * @param id 工作流ID
     * @param request 工作流执行请求
     * @return 执行记录
     */
    @PostMapping("/{id}/execute")
    public ResponseEntity<WorkflowExecution> executeWorkflow(@PathVariable String id, @RequestBody WorkflowExecutionRequest request) {
        WorkflowExecution execution = workflowService.executeWorkflow(id, request);
        return ResponseEntity.ok(execution);
    }

    /**
     * 获取工作流执行记录
     * 
     * @param workflowId 工作流ID
     * @return 执行记录列表
     */
    @GetMapping("/{workflowId}/executions")
    public ResponseEntity<List<WorkflowExecution>> getWorkflowExecutions(@PathVariable String workflowId) {
        List<WorkflowExecution> executions = workflowService.getWorkflowExecutions(workflowId);
        return ResponseEntity.ok(executions);
    }

    /**
     * 获取执行记录详情
     * 
     * @param executionId 执行记录ID
     * @return 执行记录详情
     */
    @GetMapping("/execution/{executionId}")
    public ResponseEntity<WorkflowExecution> getWorkflowExecution(@PathVariable String executionId) {
        WorkflowExecution execution = workflowService.getWorkflowExecution(executionId);
        return ResponseEntity.ok(execution);
    }
}
