package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 知识总结 — 创建 / 更新 / 覆盖内置条目时的请求参数。
 * <p>
 * 删除内置条目、删除用户条目可仅传 {@link #id}（由接口路径或单独 Delete 接口约定）。
 *
 * @author demo
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KnowLadgeReq {

    /**
     * 条目 ID。
     * <ul>
     *   <li>新建用户总结：可不传，由服务端生成</li>
     *   <li>编辑用户总结：用户条目 id（如 user-xxx）</li>
     *   <li>覆盖内置总结：内置 id（如 sum-1）</li>
     * </ul>
     */
    private String id;

    /**
     * 侧栏与卡片标题（名称）
     */
    private String title;

    /**
     * Markdown 正文
     */
    private String content;
}
