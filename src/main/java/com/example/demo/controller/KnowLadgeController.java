package com.example.demo.controller;

import com.example.demo.dto.KnowLadgeReq;
import com.example.demo.entity.KnowLadgeEntity;
import com.example.demo.service.KnowLadgeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 知识管理控制器（增删改查后续补充）
 *
 * @author demo
 * @since 1.0.0
 */
@RestController
@RequestMapping("/knowladge")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class KnowLadgeController {

    private final KnowLadgeService knowLadgeService;

    /**
     * 创建知识总结
     * <p>
     * TODO: 从 Token / Session / SecurityContext 解析当前用户 {@code userId}，未登录可为 {@code null}
     * TODO: 按需加 {@code @Valid} 并在 {@link KnowLadgeReq} 上写校验注解
     * TODO: 按需调整响应体结构、日志与错误码
     */
    @PostMapping("/createSummary")
    public ResponseEntity<Map<String, Object>> createSummary(@RequestBody KnowLadgeReq req) {
        log.info("创建知识总结请求");

        Long userId = null;
        // TODO: userId = 当前登录用户 ID

        Map<String, Object> body = new HashMap<>();
        try {
            KnowLadgeEntity saved = knowLadgeService.createSummary(req, userId);
            body.put("success", true);
            body.put("message", "创建成功");
            body.put("data", saved);
            return ResponseEntity.ok(body);
        } catch (IllegalArgumentException e) {
            log.warn("创建知识总结参数错误: {}", e.getMessage());
            body.put("success", false);
            body.put("message", e.getMessage());
            body.put("data", null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        } catch (IllegalStateException e) {
            log.warn("创建知识总结冲突: {}", e.getMessage());
            body.put("success", false);
            body.put("message", e.getMessage());
            body.put("data", null);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
        }
    }

    /**
     * 更新知识总结（id 放在 {@link KnowLadgeReq#getId()}）
     */
    @PostMapping("/updateSummary")
    public ResponseEntity<Map<String, Object>> updateSummary(@RequestBody KnowLadgeReq req) {
        log.info("更新知识总结请求");

        Long userId = null;
        // TODO: userId = 当前登录用户 ID

        Map<String, Object> body = new HashMap<>();
        if (req == null || req.getId() == null || req.getId().trim().isEmpty()) {
            body.put("success", false);
            body.put("message", "id 不能为空");
            body.put("data", null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        }

        try {
            Optional<KnowLadgeEntity> updated =
            knowLadgeService.updateSummary(req.getId().trim(), req, userId);
            if (updated.isEmpty()) {
                body.put("success", false);
                body.put("message", "记录不存在或无权限");
                body.put("data", null);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
            }
            body.put("success", true);
            body.put("message", "更新成功");
            body.put("data", updated.get());
            return ResponseEntity.ok(body);
        } catch (IllegalArgumentException e) {
            log.warn("更新知识总结参数错误: {}", e.getMessage());
            body.put("success", false);
            body.put("message", e.getMessage());
            body.put("data", null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        }
    }

    /**
     * 当前用户下的知识总结列表（未登录时 {@code userId} 为 null，只返回 {@code user_id IS NULL} 的数据）
     */
    @GetMapping("/listUserSummary")
    public ResponseEntity<Map<String, Object>> listUserSummary() {
        Long userId = null;
        // TODO: userId = 当前登录用户 ID

        List<KnowLadgeEntity> list = knowLadgeService.listSummariesForUser(userId);
        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        body.put("message", "ok");
        body.put("data", list);
        return ResponseEntity.ok(body);
    }

    /**
     * 删除知识总结（仅需 {@link KnowLadgeReq#getId()}）
     */
    @PostMapping("/deleteSummary")
    public ResponseEntity<Map<String, Object>> deleteSummary(@RequestBody KnowLadgeReq req) {
        log.info("删除知识总结请求");

        Long userId = null;
        // TODO: userId = 当前登录用户 ID

        Map<String, Object> body = new HashMap<>();
        if (req == null || req.getId() == null || req.getId().trim().isEmpty()) {
            body.put("success", false);
            body.put("message", "id 不能为空");
            body.put("data", null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        }

        try {
            boolean deleted = knowLadgeService.deleteSummary(req.getId().trim(), userId);
            if (!deleted) {
                body.put("success", false);
                body.put("message", "记录不存在或无权限");
                body.put("data", null);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
            }
            body.put("success", true);
            body.put("message", "删除成功");
            body.put("data", null);
            return ResponseEntity.ok(body);
        } catch (IllegalArgumentException e) {
            log.warn("删除知识总结参数错误: {}", e.getMessage());
            body.put("success", false);
            body.put("message", e.getMessage());
            body.put("data", null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        }
    }
}
