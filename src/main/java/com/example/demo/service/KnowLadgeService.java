package com.example.demo.service;

import com.example.demo.dto.KnowLadgeReq;
import com.example.demo.entity.KnowLadgeEntity;

import java.util.List;
import java.util.Optional;

/**
 * 知识总结（用户创作）服务接口
 *
 * @author demo
 * @since 1.0.0
 */
public interface KnowLadgeService {

    /**
     * 新建总结；{@link KnowLadgeReq#getId()} 为空时由实现类生成主键
     *
     * @param req    名称与 Markdown 内容
     * @param userId 当前用户 ID，未登录可为 null
     * @return 持久化后的实体
     */
    KnowLadgeEntity createSummary(KnowLadgeReq req, Long userId);

    /**
     * 更新总结（需校验归属，通常仅允许修改本人 {@code userId} 下的记录）
     *
     * @param id     主键
     * @param req    新标题与内容
     * @param userId 当前用户 ID，未登录可为 null
     * @return 更新后的实体；无权限或不存在时由实现类决定抛异常或返回 empty
     */
    Optional<KnowLadgeEntity> updateSummary(String id, KnowLadgeReq req, Long userId);

    /**
     * 删除总结（需校验归属）
     *
     * @param id     主键
     * @param userId 当前用户 ID，未登录可为 null
     * @return 是否删除成功
     */
    boolean deleteSummary(String id, Long userId);

    /**
     * 按主键查询
     */
    Optional<KnowLadgeEntity> getSummaryById(String id);

    /**
     * 按主键与用户查询（用于鉴权后读取）
     */
    Optional<KnowLadgeEntity> getSummaryByIdAndUserId(String id, Long userId);

    /**
     * 某用户下的总结列表，按更新时间倒序。
     * {@code userId == null} 时返回数据库中 {@code user_id IS NULL} 的总结（如游客数据）。
     */
    List<KnowLadgeEntity> listSummariesForUser(Long userId);

    /**
     * 全部总结，按更新时间倒序（管理或聚合场景）
     */
    List<KnowLadgeEntity> listAllSummariesOrderByUpdatedDesc();

    /**
     * 按标题关键字模糊查询（忽略大小写）
     */
    List<KnowLadgeEntity> searchSummariesByTitle(String keyword);
}
