package com.example.demo.repository;

import com.example.demo.entity.ChatRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 聊天记录数据访问层
 * 
 * @author demo
 * @since 1.0.0
 */
@Repository
public interface ChatRecordRepository extends JpaRepository<ChatRecordEntity, String> {

    /**
     * 根据名称查找聊天记录
     */
    List<ChatRecordEntity> findByNameContainingIgnoreCase(String name);

    /**
     * 根据目标人物查找聊天记录
     */
    List<ChatRecordEntity> findByTargetPersonContainingIgnoreCase(String targetPerson);

    /**
     * 根据分析状态查找聊天记录
     */
    List<ChatRecordEntity> findByStatus(ChatRecordEntity.AnalysisStatus status);

    /**
     * 根据聊天类型查找聊天记录
     */
    List<ChatRecordEntity> findByChatType(String chatType);

    /**
     * 查找已完成的聊天记录
     */
    @Query("SELECT c FROM ChatRecordEntity c WHERE c.status = 'COMPLETED' AND c.toneAnalysisJson IS NOT NULL")
    List<ChatRecordEntity> findCompletedRecords();

    /**
     * 根据创建时间范围查找聊天记录
     */
    List<ChatRecordEntity> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 查找最近的聊天记录
     */
    @Query("SELECT c FROM ChatRecordEntity c ORDER BY c.createdAt DESC")
    List<ChatRecordEntity> findRecentRecords();

    /**
     * 根据名称和目标人物查找聊天记录
     */
    List<ChatRecordEntity> findByNameContainingIgnoreCaseAndTargetPersonContainingIgnoreCase(
            String name, String targetPerson);

    /**
     * 统计各状态的聊天记录数量
     */
    @Query("SELECT c.status, COUNT(c) FROM ChatRecordEntity c GROUP BY c.status")
    List<Object[]> countByStatus();

    /**
     * 统计各聊天类型的记录数量
     */
    @Query("SELECT c.chatType, COUNT(c) FROM ChatRecordEntity c GROUP BY c.chatType")
    List<Object[]> countByChatType();

    /**
     * 查找指定时间范围内创建的记录
     */
    @Query("SELECT c FROM ChatRecordEntity c WHERE c.createdAt >= :startTime ORDER BY c.createdAt DESC")
    List<ChatRecordEntity> findRecordsAfter(@Param("startTime") LocalDateTime startTime);

    /**
     * 查找指定时间范围内更新的记录
     */
    @Query("SELECT c FROM ChatRecordEntity c WHERE c.updatedAt >= :startTime ORDER BY c.updatedAt DESC")
    List<ChatRecordEntity> findRecordsUpdatedAfter(@Param("startTime") LocalDateTime startTime);
}
