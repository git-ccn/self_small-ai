package com.example.demo.service.impl;

import com.example.demo.dto.KnowLadgeReq;
import com.example.demo.entity.KnowLadgeEntity;
import com.example.demo.repository.KnowLadgeRepository;
import com.example.demo.service.KnowLadgeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 知识总结服务实现（方法体待补充）
 *
 * @author demo
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class KnowLadgeServiceImpl implements KnowLadgeService {

    private final KnowLadgeRepository knowLadgeRepository;

    @Override
    public KnowLadgeEntity createSummary(KnowLadgeReq req, Long userId) {
        if (req == null) {
            throw new IllegalArgumentException("请求体不能为空");
        }
        String title = req.getTitle() == null ? "" : req.getTitle().trim();
        String content = req.getContent() == null ? "" : req.getContent().trim();
        if (title.isEmpty()) {
            throw new IllegalArgumentException("标题不能为空");
        }
        if (content.isEmpty()) {
            throw new IllegalArgumentException("内容不能为空");
        }

        String id = Optional.ofNullable(req.getId())
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .orElse(null);
        if (id != null) {
            if (knowLadgeRepository.existsById(id)) {
                throw new IllegalStateException("总结 ID 已存在: " + id);
            }
        } else {
            id = "user-" + System.currentTimeMillis() + "-"
                    + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        }
        if (id.length() > 64) {
            id = id.substring(0, 64);
        }

        KnowLadgeEntity entity = KnowLadgeEntity.builder()
                .id(id)
                .userId(userId)
                .title(title)
                .content(content)
                .build();

        KnowLadgeEntity saved = knowLadgeRepository.save(entity);
        log.info("创建知识总结: id={}, userId={}", saved.getId(), userId);
        return saved;
    }

    @Override
    public Optional<KnowLadgeEntity> updateSummary(String id, KnowLadgeReq req, Long userId) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("id 不能为空");
        }
        if (req == null) {
            throw new IllegalArgumentException("请求体不能为空");
        }
        String title = req.getTitle() == null ? "" : req.getTitle().trim();
        String content = req.getContent() == null ? "" : req.getContent().trim();
        if (title.isEmpty()) {
            throw new IllegalArgumentException("标题不能为空");
        }
        if (content.isEmpty()) {
            throw new IllegalArgumentException("内容不能为空");
        }

        String pid = id.trim();
        Optional<KnowLadgeEntity> existing = knowLadgeRepository.findByIdAndUserId(pid, userId);
        if (existing.isEmpty()) {
            log.debug("updateSummary: 不存在或无权限 id={}, userId={}", pid, userId);
            return Optional.empty();
        }

        KnowLadgeEntity entity = existing.get();
        entity.setTitle(title);
        entity.setContent(content);
        KnowLadgeEntity saved = knowLadgeRepository.save(entity);
        log.info("更新知识总结: id={}, userId={}", pid, userId);
        return Optional.of(saved);
    }

    @Override
    public boolean deleteSummary(String id, Long userId) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("id 不能为空");
        }
        String pid = id.trim();
        Optional<KnowLadgeEntity> existing = knowLadgeRepository.findByIdAndUserId(pid, userId);
        if (existing.isEmpty()) {
            log.debug("deleteSummary: 不存在或无权限 id={}, userId={}", pid, userId);
            return false;
        }
        knowLadgeRepository.delete(existing.get());
        log.info("删除知识总结: id={}, userId={}", pid, userId);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<KnowLadgeEntity> getSummaryById(String id) {
        // TODO: knowLadgeRepository.findById(id)
        log.debug("getSummaryById: id={}", id);
        return Optional.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<KnowLadgeEntity> getSummaryByIdAndUserId(String id, Long userId) {
        // TODO: knowLadgeRepository.findByIdAndUserId(id, userId)
        log.debug("getSummaryByIdAndUserId: id={}, userId={}", id, userId);
        return Optional.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public List<KnowLadgeEntity> listSummariesForUser(Long userId) {
        log.debug("listSummariesForUser: userId={}", userId);
        if (userId == null) {
            return knowLadgeRepository.findByUserIdIsNullOrderByUpdatedAtDesc();
        }
        return knowLadgeRepository.findByUserIdOrderByUpdatedAtDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<KnowLadgeEntity> listAllSummariesOrderByUpdatedDesc() {
        // TODO: knowLadgeRepository.findAllByOrderByUpdatedAtDesc()
        log.debug("listAllSummariesOrderByUpdatedDesc");
        return Collections.emptyList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<KnowLadgeEntity> searchSummariesByTitle(String keyword) {
        // TODO: knowLadgeRepository.findByTitleContainingIgnoreCase(keyword)，按需处理 keyword 空串
        log.debug("searchSummariesByTitle: keyword={}", keyword);
        return Collections.emptyList();
    }
}
