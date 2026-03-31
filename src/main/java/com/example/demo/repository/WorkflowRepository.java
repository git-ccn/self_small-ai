package com.example.demo.repository;

import com.example.demo.entity.Workflow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * AI工作流Repository
 * 
 * @author demo
 * @since 1.0.0
 */
@Repository
public interface WorkflowRepository extends JpaRepository<Workflow, String> {

    /**
     * 根据创建者ID查询工作流列表
     * 
     * @param creatorId 创建者ID
     * @return 工作流列表
     */
    List<Workflow> findByCreatorId(String creatorId);

    /**
     * 根据状态查询工作流列表
     * 
     * @param status 工作流状态
     * @return 工作流列表
     */
    List<Workflow> findByStatus(String status);
}
