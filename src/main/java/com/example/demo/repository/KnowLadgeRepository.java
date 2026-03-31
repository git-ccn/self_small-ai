package com.example.demo.repository;

import com.example.demo.entity.KnowLadgeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 知识总结（用户创作）数据访问层
 *
 * @author demo
 * @since 1.0.0
 */
@Repository
public interface KnowLadgeRepository extends JpaRepository<KnowLadgeEntity, String> {

    /**
     * 按用户查询全部总结（创建时间升序，便于与前端列表顺序对齐时可改用 OrderBy）
     */
    List<KnowLadgeEntity> findByUserId(Long userId);

    /**
     * 按用户查询，最近更新在前
     */
    List<KnowLadgeEntity> findByUserIdOrderByUpdatedAtDesc(Long userId);

    /**
     * 未绑定用户（userId 为空）的总结，最近更新在前
     */
    List<KnowLadgeEntity> findByUserIdIsNullOrderByUpdatedAtDesc();

    /**
     * 标题模糊查询（忽略大小写）
     */
    List<KnowLadgeEntity> findByTitleContainingIgnoreCase(String keyword);

    /**
     * 按用户 + 主键查询（更新/删除前校验归属）
     */
    Optional<KnowLadgeEntity> findByIdAndUserId(String id, Long userId);

    /**
     * 按用户 + 主键删除
     */
    void deleteByIdAndUserId(String id, Long userId);

    /**
     * 全部总结，最近更新在前
     */
    List<KnowLadgeEntity> findAllByOrderByUpdatedAtDesc();
}
