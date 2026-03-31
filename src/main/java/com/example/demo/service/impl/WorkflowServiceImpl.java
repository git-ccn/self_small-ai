package com.example.demo.service.impl;

import com.example.demo.entity.Workflow;
import com.example.demo.entity.WorkflowExecution;
import com.example.demo.repository.WorkflowRepository;
import com.example.demo.repository.WorkflowExecutionRepository;
import com.example.demo.service.WorkflowService;
import com.example.demo.dto.WorkflowRequest;
import com.example.demo.dto.WorkflowExecutionRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * AI工作流服务实现类
 * 
 * @author demo
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class WorkflowServiceImpl implements WorkflowService {

    private final WorkflowRepository workflowRepository;
    private final WorkflowExecutionRepository workflowExecutionRepository;

    @Override
    public Workflow createWorkflow(WorkflowRequest request) {
        Workflow workflow = Workflow.builder()
                .name(request.getName())
                .description(request.getDescription())
                .creatorId(request.getCreatorId())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .status(request.getStatus() != null ? request.getStatus() : "draft")
                .nodes(request.getNodes())
                .edges(request.getEdges())
                .build();
        return workflowRepository.save(workflow);
    }

    @Override
    public Workflow updateWorkflow(String id, WorkflowRequest request) {
        Optional<Workflow> optionalWorkflow = workflowRepository.findById(id);
        if (optionalWorkflow.isPresent()) {
            Workflow workflow = optionalWorkflow.get();
            workflow.setName(request.getName());
            workflow.setDescription(request.getDescription());
            workflow.setStatus(request.getStatus());
            workflow.setNodes(request.getNodes());
            workflow.setEdges(request.getEdges());
            workflow.setUpdatedAt(LocalDateTime.now());
            return workflowRepository.save(workflow);
        } else {
            throw new RuntimeException("Workflow not found with id: " + id);
        }
    }

    @Override
    public void deleteWorkflow(String id) {
        workflowRepository.deleteById(id);
    }

    @Override
    public Workflow getWorkflow(String id) {
        return workflowRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Workflow not found with id: " + id));
    }

    @Override
    public List<Workflow> getWorkflows(String creatorId) {
        return workflowRepository.findByCreatorId(creatorId);
    }

    @Override
    public WorkflowExecution executeWorkflow(String id, WorkflowExecutionRequest request) {
        // 验证工作流是否存在
        Workflow workflow = getWorkflow(id);
        
        // 创建执行记录
        WorkflowExecution execution = WorkflowExecution.builder()
                .workflowId(id)
                .status("running")
                .startedAt(LocalDateTime.now())
                .executorId(request.getExecutorId())
                .build();
        
        // 保存执行记录
        execution = workflowExecutionRepository.save(execution);
        
        // TODO: 异步执行工作流逻辑
        // 这里可以根据工作流的nodes和edges执行具体的工作流逻辑
        // 执行完成后更新执行记录状态
        
        // 模拟执行完成
        execution.setStatus("completed");
        execution.setEndedAt(LocalDateTime.now());
        execution.setResult("{\"output\": \"Workflow executed successfully\"}");
        return workflowExecutionRepository.save(execution);
    }

    @Override
    public List<WorkflowExecution> getWorkflowExecutions(String workflowId) {
        return workflowExecutionRepository.findByWorkflowId(workflowId);
    }

    @Override
    public WorkflowExecution getWorkflowExecution(String executionId) {
        return workflowExecutionRepository.findById(executionId)
                .orElseThrow(() -> new RuntimeException("Workflow execution not found with id: " + executionId));
    }
}
