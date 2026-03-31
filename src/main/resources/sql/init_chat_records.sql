-- 创建聊天记录表
CREATE TABLE IF NOT EXISTS chat_records (
    id VARCHAR(36) PRIMARY KEY COMMENT '记录ID',
    name VARCHAR(255) NOT NULL COMMENT '聊天记录名称',
    target_person VARCHAR(100) NOT NULL COMMENT '目标分析人物',
    chat_type VARCHAR(20) NOT NULL COMMENT '聊天类型（wechat, qq, simple）',
    content TEXT COMMENT '聊天记录内容',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '分析状态',
    tone_analysis TEXT COMMENT '语气分析结果（JSON格式）',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_name (name),
    INDEX idx_target_person (target_person),
    INDEX idx_status (status),
    INDEX idx_chat_type (chat_type),
    INDEX idx_created_at (created_at),
    INDEX idx_updated_at (updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='聊天记录表';
