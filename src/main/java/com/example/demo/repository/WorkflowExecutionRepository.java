package com.example.demo.repository;

import com.example.demo.entity.WorkflowExecution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * AI工作流执行记录Repository
 * 
 * @author demo
 * @since 1.0.0
 */
@Repository
public interface WorkflowExecutionRepository extends JpaRepository<WorkflowExecution, String> {

    /**
     * 根据工作流ID查询执行记录列表
     * 
     * @param workflowId 工作流ID
     * @return 执行记录列表
     */
    List<WorkflowExecution> findByWorkflowId(String workflowId);

    /**
     * 根据状态查询执行记录列表
     * 
     * @param status 执行状态
     * @return 执行记录列表
     */
    List<WorkflowExecution> findByStatus(String status);
}
