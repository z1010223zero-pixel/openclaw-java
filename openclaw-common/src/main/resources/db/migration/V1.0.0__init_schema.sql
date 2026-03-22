-- OpenClaw Java 数据库初始化脚本
-- 版本: V1.0.0
-- 数据库: PostgreSQL

-- ============================================
-- 1. 渠道相关表
-- ============================================

-- 渠道配置表
CREATE TABLE IF NOT EXISTS channel (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    type VARCHAR(32) NOT NULL,  -- TELEGRAM, DISCORD, WEBHOOK, SLACK, etc.
    config JSONB,  -- 渠道特定配置
    status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',  -- ACTIVE, INACTIVE, ERROR
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(64),
    updated_by VARCHAR(64)
);

COMMENT ON TABLE channel IS '渠道配置表';
CREATE INDEX idx_channel_type ON channel(type);
CREATE INDEX idx_channel_status ON channel(status);

-- 渠道账号表
CREATE TABLE IF NOT EXISTS channel_account (
    id VARCHAR(64) PRIMARY KEY,
    channel_id VARCHAR(64) NOT NULL REFERENCES channel(id),
    account_id VARCHAR(128) NOT NULL,  -- 外部账号ID
    account_name VARCHAR(256),
    account_type VARCHAR(32),  -- USER, BOT, GROUP
    metadata JSONB,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(channel_id, account_id)
);

COMMENT ON TABLE channel_account IS '渠道账号表';
CREATE INDEX idx_channel_account_channel ON channel_account(channel_id);

-- 消息日志表
CREATE TABLE IF NOT EXISTS message_log (
    id BIGSERIAL PRIMARY KEY,
    channel_id VARCHAR(64) NOT NULL,
    session_id VARCHAR(64),
    message_id VARCHAR(128),  -- 外部消息ID
    direction VARCHAR(16) NOT NULL,  -- INBOUND, OUTBOUND
    message_type VARCHAR(32),  -- TEXT, IMAGE, FILE, etc.
    content TEXT,
    metadata JSONB,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE message_log IS '消息日志表';
CREATE INDEX idx_message_log_channel ON message_log(channel_id);
CREATE INDEX idx_message_log_session ON message_log(session_id);
CREATE INDEX idx_message_log_created ON message_log(created_at);

-- ============================================
-- 2. 会话相关表
-- ============================================

-- 会话表
CREATE TABLE IF NOT EXISTS session (
    id VARCHAR(64) PRIMARY KEY,
    channel_id VARCHAR(64) NOT NULL,
    channel_account_id VARCHAR(64),
    agent_id VARCHAR(64),
    status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',  -- ACTIVE, PAUSED, ENDED, ERROR
    context JSONB,  -- 会话上下文
    metadata JSONB,
    started_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ended_at TIMESTAMP WITH TIME ZONE,
    last_activity_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE session IS '会话表';
CREATE INDEX idx_session_channel ON session(channel_id);
CREATE INDEX idx_session_agent ON session(agent_id);
CREATE INDEX idx_session_status ON session(status);
CREATE INDEX idx_session_last_activity ON session(last_activity_at);

-- 会话事件表
CREATE TABLE IF NOT EXISTS session_event (
    id BIGSERIAL PRIMARY KEY,
    session_id VARCHAR(64) NOT NULL,
    event_type VARCHAR(32) NOT NULL,  -- MESSAGE, STATE_CHANGE, ERROR, etc.
    event_data JSONB,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE session_event IS '会话事件表';
CREATE INDEX idx_session_event_session ON session_event(session_id);
CREATE INDEX idx_session_event_type ON session_event(event_type);

-- ============================================
-- 3. Agent 相关表
-- ============================================

-- Agent 配置表
CREATE TABLE IF NOT EXISTS agent (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    description TEXT,
    type VARCHAR(32) NOT NULL,  -- CHAT, CODING, TASK, etc.
    model_provider VARCHAR(32) NOT NULL,  -- OPENAI, ANTHROPIC, GOOGLE, etc.
    model_name VARCHAR(128) NOT NULL,
    system_prompt TEXT,
    config JSONB,  -- Agent 特定配置 (temperature, max_tokens, etc.)
    capabilities JSONB,  -- 能力标签
    tools JSONB,  -- 可用工具列表
    skills JSONB,  -- 可用技能列表
    status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',  -- ACTIVE, INACTIVE, MAINTENANCE
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(64),
    updated_by VARCHAR(64)
);

COMMENT ON TABLE agent IS 'Agent配置表';
CREATE INDEX idx_agent_type ON agent(type);
CREATE INDEX idx_agent_status ON agent(status);
CREATE INDEX idx_agent_model_provider ON agent(model_provider);

-- Agent 任务表
CREATE TABLE IF NOT EXISTS agent_task (
    id VARCHAR(64) PRIMARY KEY,
    agent_id VARCHAR(64) NOT NULL REFERENCES agent(id),
    session_id VARCHAR(64),
    parent_task_id VARCHAR(64),
    type VARCHAR(32) NOT NULL,  -- CHAT, EXECUTE, REASONING, etc.
    input TEXT,
    output TEXT,
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING',  -- PENDING, RUNNING, COMPLETED, FAILED, CANCELLED
    error_message TEXT,
    metadata JSONB,
    priority INTEGER NOT NULL DEFAULT 0,
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE agent_task IS 'Agent任务表';
CREATE INDEX idx_agent_task_agent ON agent_task(agent_id);
CREATE INDEX idx_agent_task_session ON agent_task(session_id);
CREATE INDEX idx_agent_task_status ON agent_task(status);
CREATE INDEX idx_agent_task_created ON agent_task(created_at);

-- Agent 执行记录表
CREATE TABLE IF NOT EXISTS agent_execution (
    id BIGSERIAL PRIMARY KEY,
    task_id VARCHAR(64) NOT NULL,
    agent_id VARCHAR(64) NOT NULL,
    step INTEGER NOT NULL,
    action VARCHAR(32) NOT NULL,  -- THINK, TOOL_CALL, RESPOND, etc.
    input TEXT,
    output TEXT,
    tokens_used INTEGER,
    latency_ms INTEGER,
    metadata JSONB,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE agent_execution IS 'Agent执行记录表';
CREATE INDEX idx_agent_execution_task ON agent_execution(task_id);
CREATE INDEX idx_agent_execution_agent ON agent_execution(agent_id);

-- ============================================
-- 4. 工具相关表
-- ============================================

-- 工具表
CREATE TABLE IF NOT EXISTS tool (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    description TEXT,
    type VARCHAR(32) NOT NULL,  -- BUILTIN, HTTP, SCRIPT, MCP
    category VARCHAR(64),  -- 分类
    schema JSONB,  -- 输入输出 schema
    config JSONB,  -- 工具配置
    permissions JSONB,  -- 权限要求
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(64),
    updated_by VARCHAR(64)
);

COMMENT ON TABLE tool IS '工具表';
CREATE INDEX idx_tool_type ON tool(type);
CREATE INDEX idx_tool_category ON tool(category);

-- ============================================
-- 5. 技能相关表
-- ============================================

-- 技能表
CREATE TABLE IF NOT EXISTS skill (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    description TEXT,
    version VARCHAR(32) NOT NULL DEFAULT '1.0.0',
    type VARCHAR(32) NOT NULL,  -- BUILTIN, CUSTOM, EXTERNAL
    category VARCHAR(64),
    triggers JSONB,  -- 触发条件
    workflow JSONB,  -- 工作流定义
    config JSONB,  -- 技能配置
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    priority INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(64),
    updated_by VARCHAR(64)
);

COMMENT ON TABLE skill IS '技能表';
CREATE INDEX idx_skill_type ON skill(type);
CREATE INDEX idx_skill_category ON skill(category);

-- ============================================
-- 6. 记忆相关表
-- ============================================

-- 记忆记录表
CREATE TABLE IF NOT EXISTS memory_record (
    id VARCHAR(64) PRIMARY KEY,
    agent_id VARCHAR(64),
    session_id VARCHAR(64),
    type VARCHAR(32) NOT NULL,  -- SHORT_TERM, LONG_TERM, EPISODIC, SEMANTIC
    content TEXT NOT NULL,
    embedding_id VARCHAR(128),  -- Milvus 向量ID
    metadata JSONB,
    importance REAL DEFAULT 0.5,
    access_count INTEGER DEFAULT 0,
    last_accessed_at TIMESTAMP WITH TIME ZONE,
    expires_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE memory_record IS '记忆记录表';
CREATE INDEX idx_memory_record_agent ON memory_record(agent_id);
CREATE INDEX idx_memory_record_session ON memory_record(session_id);
CREATE INDEX idx_memory_record_type ON memory_record(type);
CREATE INDEX idx_memory_record_embedding ON memory_record(embedding_id);

-- ============================================
-- 7. 配置相关表
-- ============================================

-- 配置项表
CREATE TABLE IF NOT EXISTS config_item (
    id VARCHAR(64) PRIMARY KEY,
    key VARCHAR(256) NOT NULL UNIQUE,
    value TEXT,
    type VARCHAR(32) NOT NULL DEFAULT 'STRING',  -- STRING, NUMBER, BOOLEAN, JSON
    category VARCHAR(64),
    description TEXT,
    is_encrypted BOOLEAN NOT NULL DEFAULT FALSE,
    is_dynamic BOOLEAN NOT NULL DEFAULT TRUE,  -- 是否支持热更新
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE config_item IS '配置项表';
CREATE INDEX idx_config_item_key ON config_item(key);
CREATE INDEX idx_config_item_category ON config_item(category);

-- ============================================
-- 8. 插件相关表
-- ============================================

-- 插件表
CREATE TABLE IF NOT EXISTS plugin (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    description TEXT,
    version VARCHAR(32) NOT NULL,
    type VARCHAR(32) NOT NULL,  -- JAR, SCRIPT, REMOTE
    main_class VARCHAR(256),
    config JSONB,
    permissions JSONB,
    status VARCHAR(16) NOT NULL DEFAULT 'DISABLED',  -- ENABLED, DISABLED, ERROR
    loaded_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE plugin IS '插件表';
CREATE INDEX idx_plugin_status ON plugin(status);

-- ============================================
-- 9. 定时任务相关表
-- ============================================

-- 定时任务表
CREATE TABLE IF NOT EXISTS cron_job (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    description TEXT,
    cron_expression VARCHAR(64) NOT NULL,
    handler VARCHAR(256) NOT NULL,  -- 处理器类名或脚本
    params JSONB,
    status VARCHAR(16) NOT NULL DEFAULT 'ENABLED',  -- ENABLED, DISABLED, PAUSED
    last_run_at TIMESTAMP WITH TIME ZONE,
    next_run_at TIMESTAMP WITH TIME ZONE,
    last_run_status VARCHAR(16),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE cron_job IS '定时任务表';
CREATE INDEX idx_cron_job_status ON cron_job(status);
CREATE INDEX idx_cron_job_next_run ON cron_job(next_run_at);

-- ============================================
-- 10. 路由相关表
-- ============================================

-- 路由规则表
CREATE TABLE IF NOT EXISTS router_rule (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    description TEXT,
    priority INTEGER NOT NULL DEFAULT 0,
    conditions JSONB NOT NULL,  -- 匹配条件
    target_agent_id VARCHAR(64),
    target_skill_id VARCHAR(64),
    target_action VARCHAR(256),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE router_rule IS '路由规则表';
CREATE INDEX idx_router_rule_priority ON router_rule(priority DESC);
CREATE INDEX idx_router_rule_enabled ON router_rule(enabled);

-- ============================================
-- 11. 审计日志表
-- ============================================

CREATE TABLE IF NOT EXISTS audit_log (
    id BIGSERIAL PRIMARY KEY,
    action VARCHAR(64) NOT NULL,
    resource_type VARCHAR(64),
    resource_id VARCHAR(64),
    user_id VARCHAR(64),
    session_id VARCHAR(64),
    old_value JSONB,
    new_value JSONB,
    ip_address VARCHAR(64),
    user_agent TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE audit_log IS '审计日志表';
CREATE INDEX idx_audit_log_action ON audit_log(action);
CREATE INDEX idx_audit_log_resource ON audit_log(resource_type, resource_id);
CREATE INDEX idx_audit_log_user ON audit_log(user_id);
CREATE INDEX idx_audit_log_created ON audit_log(created_at);

-- ============================================
-- 初始化数据
-- ============================================

-- 插入默认配置
INSERT INTO config_item (id, key, value, type, category, description) VALUES
('cfg-001', 'agent.default.model', 'gpt-4o', 'STRING', 'agent', '默认AI模型'),
('cfg-002', 'agent.default.temperature', '0.7', 'NUMBER', 'agent', '默认温度参数'),
('cfg-003', 'agent.default.max_tokens', '4096', 'NUMBER', 'agent', '默认最大Token数'),
('cfg-004', 'session.timeout.minutes', '30', 'NUMBER', 'session', '会话超时时间(分钟)'),
('cfg-005', 'memory.max_records', '1000', 'NUMBER', 'memory', '最大记忆记录数'),
('cfg-006', 'gateway.rate_limit.requests_per_minute', '60', 'NUMBER', 'gateway', '网关限流(请求/分钟)')
ON CONFLICT (key) DO NOTHING;