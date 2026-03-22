# OpenClaw Java 架构设计文档

> 版本: 1.0.0  
> 日期: 2026-03-21  
> 状态: 正式发布

---

## 1. 项目概述

### 1.1 项目背景

OpenClaw 是一个 AI Agent 运行时框架，旨在为 AI Agent 提供完整的运行时环境、技能系统、任务调度和消息路由能力。本项目是 OpenClaw 的 Java 实现版本，采用微服务架构，基于 Spring Boot 3.x 和 Spring Cloud 构建。

### 1.2 设计目标

1. **高可用性**: 支持分布式部署，无单点故障
2. **可扩展性**: 模块化设计，支持水平扩展
3. **可维护性**: 清晰的模块划分和接口定义
4. **高性能**: 异步消息处理，缓存优化，向量检索
5. **安全性**: 完整的认证授权机制，操作审计

### 1.3 核心功能

| 功能模块 | 描述 |
|---------|------|
| AI Agent 运行时 | 多模型支持、推理引擎、任务编排 |
| 技能系统 | 技能解析、匹配、执行、生命周期管理 |
| 任务调度 | 定时任务、分布式调度、任务依赖 |
| 消息路由 | 多渠道接入、消息分发、协议转换 |
| 记忆系统 | 短期记忆、长期记忆、向量检索 |
| 工具系统 | 工具注册、沙箱执行、安全控制 |

---

## 2. 现有代码结构分析

### 2.1 项目结构概览

```
openclaw-java/
├── pom.xml                          # 父POM，定义12个模块
├── SPEC-01-project-structure.md    # 项目结构规范
├── SPEC-02-service-dependencies.md # 服务依赖规范
├── openclaw-common/                 # 公共模块（已创建）
│   └── src/main/java/com/openclaw/common/
│       ├── exception/               # 异常体系
│       └── model/                   # 数据模型
└── openclaw-gateway-service/        # 网关服务（已创建）
    └── pom.xml
```

### 2.2 模块清单

| 模块名称 | 状态 | 描述 |
|---------|------|------|
| openclaw-common | 已创建 | 公共模块：常量、枚举、异常、DTO、工具类 |
| openclaw-gateway | 规划中 | 网关服务：路由、限流、认证 |
| openclaw-channel | 规划中 | 渠道服务：多渠道适配、消息分发 |
| openclaw-session | 规划中 | 会话服务：状态管理、上下文管理 |
| openclaw-agent | 规划中 | Agent服务：AI运行时、推理引擎 |
| openclaw-tool | 规划中 | 工具服务：注册、执行、沙箱 |
| openclaw-skill | 规划中 | 技能服务：解析、匹配、执行 |
| openclaw-memory | 规划中 | 记忆服务：向量存储、语义检索 |
| openclaw-config | 规划中 | 配置服务：热加载、Schema验证 |
| openclaw-plugin | 规划中 | 插件服务：动态加载、生命周期 |
| openclaw-cron | 规划中 | 定时任务：分布式调度、XXL-Job |
| openclaw-router | 规划中 | 路由服务：负载均衡、流量分配 |

### 2.3 技术栈选型

#### 2.3.1 核心技术

| 类别 | 技术选型 | 版本 | 说明 |
|------|---------|------|------|
| 框架 | Spring Boot | 3.2.5 | Java 21 支持 |
| 微服务 | Spring Cloud | 2023.0.1 | Gateway + LoadBalancer |
| AI | Spring AI | 1.0.0-M4 | 多模型统一接口 |
| 数据库 | PostgreSQL | 42.7.3 | 主数据存储 |
| ORM | MyBatis-Plus | 3.5.6 | 快速CRUD |
| 缓存 | Redisson | 3.28.0 | 分布式锁/缓存 |
| 向量库 | Milvus | 2.4.1 | 语义检索 |
| 消息队列 | RabbitMQ | 5.21.0 | 异步通信 |
| 配置中心 | Nacos | 2.3.2 | 动态配置 |
| 任务调度 | XXL-Job | 2.4.0 | 分布式调度 |

#### 2.3.2 辅助技术

| 类别 | 技术选型 | 版本 |
|------|---------|------|
| JSON | Jackson | 2.17.0 |
| 验证 | Jakarta Validation | 3.0.2 |
| 文档 | SpringDoc OpenAPI | 2.5.0 |
| 监控 | Micrometer + Prometheus | 1.12.5 |
| 工具库 | Hutool + Guava + Commons-Lang3 | latest |
| 安全 | JWT (jjwt) | 0.12.5 |

---

## 3. 系统架构设计

### 3.1 整体架构图

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              客户端层                                        │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐      │
│  │  Web App │  │ Discord  │  │Telegram  │  │ 微信     │  │  Email   │      │
│  └────┬─────┘  └────┬─────┘  └────┬─────┘  └────┬─────┘  └────┬─────┘      │
└───────┼─────────────┼─────────────┼─────────────┼─────────────┼────────────┘
        │             │             │             │             │
        ▼             ▼             ▼             ▼             ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                            网关层 (Gateway)                                 │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │  Spring Cloud Gateway + JWT Auth + Rate Limiter + Circuit Breaker  │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
└────────────────────────────────┬───────────────────────────────────────────┘
                                 │
        ┌────────────────────────┼────────────────────────┐
        │                        │                        │
        ▼                        ▼                        ▼
┌───────────────┐      ┌─────────────────┐      ┌─────────────────┐
│  渠道服务      │      │   Agent 服务    │      │   技能服务      │
│  (Channel)    │      │   (Agent)       │      │   (Skill)       │
│               │      │                 │      │                 │
│ • 消息接入     │      │ • AI 推理        │      │ • 技能解析       │
│ • 协议转换     │      │ • 任务编排       │      │ • 技能匹配       │
│ • 消息分发     │      │ • 工具调用       │      │ • 技能执行       │
└───────┬───────┘      └────────┬────────┘      └────────┬────────┘
        │                       │                        │
        └───────────────────────┼────────────────────────┘
                                │
        ┌───────────────────────┼───────────────────────┐
        │                       │                       │
        ▼                       ▼                       ▼
┌───────────────┐      ┌─────────────────┐      ┌─────────────────┐
│  会话服务      │      │   记忆服务      │      │   工具服务      │
│  (Session)    │      │   (Memory)      │      │   (Tool)        │
│               │      │                 │      │                 │
│ • 状态管理     │      │ • 短期记忆       │      │ • 工具注册      │
│ • 上下文管理   │      │ • 长期记忆       │      │ • 沙箱执行      │
│ • 超时处理     │      │ • 向量检索       │      │ • 安全控制      │
└───────────────┘      └────────┬────────┘      └────────┬────────┘
                                │                       │
                                └───────────────────────┘
                                                 │
        ┌────────────────────────────────────────┼────────────────────────────────────────┐
        │                        │               │                                        │
        ▼                        ▼               ▼                                        ▼
┌───────────────┐      ┌─────────────────┐      ┌─────────────────┐            ┌─────────────────┐
│  配置服务      │      │   插件服务      │      │   定时任务      │            │   路由服务      │
│  (Config)     │      │   (Plugin)     │      │   (Cron)        │            │   (Router)      │
│               │      │                 │      │                 │            │                 │
│ • 动态配置    │      │ • 插件加载      │      │ • 分布式调度    │            │ • 负载均衡      │
│ • Schema验证  │      │ • 生命周期      │      │ • 任务执行      │            │ • 流量分配      │
│ • 热更新      │      │ • SPI机制       │      │ • 失败重试      │            │ • 故障转移      │
└───────────────┘      └─────────────────┘      └─────────────────┘            └─────────────────┘
                                                 │
                                                 ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                              数据层                                          │
│  ┌────────────┐  ┌────────────┐  ┌────────────┐  ┌────────────┐  ┌────────┐  │
│  │ PostgreSQL │  │   Redis    │  │  Milvus    │  │ RabbitMQ  │  │ Nacos  │  │
│  │  (主数据)   │  │ (缓存/锁)  │  │ (向量存储)  │  │ (消息队列) │  │(配置)  │  │
│  └────────────┘  └────────────┘  └────────────┘  └────────────┘  └────────┘  │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 3.2 模块职责划分

#### 3.2.1 Gateway (网关服务)

**职责**:
- 统一入口，请求路由
- 身份认证与授权
- 限流与熔断
- 请求日志与链路追踪

**核心组件**:
```java
// 核心接口
public interface GatewayService {
    RouteResult route(Request request);
    AuthResult authenticate(Request request);
    RateLimitResult checkRateLimit(String userId);
}
```

#### 3.2.2 Channel (渠道服务)

**职责**:
- 多协议接入（WebSocket、HTTP Webhook、TCP）
- 消息格式标准化
- 消息分发与路由

**架构要点**:
- 适配器模式：每种渠道一个适配器
- 消息队列：异步处理高并发
- 消息日志：完整审计追踪

```java
// 渠道适配器接口
public interface ChannelAdapter {
    void connect(ChannelConfig config);
    void disconnect();
    Message receive();
    void send(Message message);
    boolean isConnected();
}

// 消息分发器
public interface MessageDispatcher {
    void dispatch(Message message);
    void registerHandler(ChannelType type, MessageHandler handler);
}
```

#### 3.2.3 Session (会话服务)

**职责**:
- 会话生命周期管理
- 上下文状态存储
- 会话超时处理

```java
public interface SessionService {
    Session createSession(SessionContext context);
    Session getSession(String sessionId);
    void updateSession(Session session);
    void closeSession(String sessionId);
    
    // 状态管理
    void setContext(String sessionId, String key, Object value);
    Object getContext(String sessionId, String key);
    
    // 超时管理
    void scheduleTimeout(String sessionId, Duration timeout);
    void cancelTimeout(String sessionId);
}
```

#### 3.2.4 Agent (Agent 服务)

**职责**:
- AI 模型调用管理
- 推理引擎
- 任务编排与执行
- 工具调用协调

**核心架构**:
```
┌─────────────────────────────────────────────────────────┐
│                    Agent Orchestrator                    │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐     │
│  │   Planner   │→ │   Executor  │→ │   Observer  │     │
│  └─────────────┘  └─────────────┘  └─────────────┘     │
│         ↑                ↓                              │
│  ┌─────────────────────────────────────────────────┐   │
│  │              Reasoning Engine                    │   │
│  │  • Chain-of-Thought                            │   │
│  │  • ReAct                                       │   │
│  │  • Tool Use                                    │   │
│  └─────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────┘
```

```java
public interface AgentService {
    AgentResponse execute(AgentRequest request);
    TaskStatus getTaskStatus(String taskId);
    void cancelTask(String taskId);
    
    // 能力管理
    List<AgentCapability> getCapabilities(String agentId);
    void registerTool(String agentId, Tool tool);
}

public interface AgentOrchestrator {
    ExecutionPlan plan(AgentRequest request);
    ExecutionResult execute(ExecutionPlan plan);
    void observe(ExecutionContext context);
}
```

#### 3.2.5 Skill (技能服务)

**职责**:
- 技能定义与元数据解析
- 技能匹配与选择
- 技能执行与结果处理

```java
public interface SkillService {
    Skill parseSkill(Path skillPath);
    List<SkillMatch> matchSkills(String userInput);
    SkillExecutionResult execute(Skill skill, Map<String, Object> params);
    
    // 生命周期
    void enableSkill(String skillId);
    void disableSkill(String skillId);
    void reloadSkill(String skillId);
}
```

#### 3.2.6 Tool (工具服务)

**职责**:
- 工具注册与发现
- 参数验证
- 沙箱执行
- 执行结果缓存

```java
public interface ToolService {
    void registerTool(Tool tool);
    void unregisterTool(String toolId);
    Tool getTool(String toolId);
    List<Tool> listTools(ToolFilter filter);
    
    // 执行
    ToolResult execute(ToolCall call);
    ToolResult executeAsync(ToolCall call);
}

public interface SandboxExecutor {
    ExecutionResult execute(ToolCall call, SandboxConfig config);
    boolean validateScript(String script);
    void setMemoryLimit(long bytes);
    void setTimeLimit(long millis);
}
```

#### 3.2.7 Memory (记忆服务)

**职责**:
- 短期记忆（会话级）
- 长期记忆（持久化）
- 向量语义检索

```java
public interface MemoryService {
    // 存储
    void save(Memory memory);
    void saveBatch(List<Memory> memories);
    
    // 检索
    List<Memory> query(MemoryQuery query);
    List<Memory> semanticSearch(String text, int topK);
    
    // 管理
    void prune(String userId, Duration olderThan);
    MemoryStats getStats(String userId);
}
```

#### 3.2.8 Config (配置服务)

**职责**:
- 集中配置管理
- Schema 验证
- 动态热更新
- 配置版本管理

```java
public interface ConfigService {
    String getConfig(String key);
    String getConfig(String key, String defaultValue);
    void setConfig(String key, String value);
    void setConfig(String key, String value, ConfigMetadata metadata);
    
    // 监听
    void addListener(String pattern, ConfigChangeListener listener);
    
    // 验证
    boolean validate(String key, Object value);
    ValidationResult validateAll(Map<String, Object> configs);
}
```

#### 3.2.9 Plugin (插件服务)

**职责**:
- 插件动态加载
- 生命周期管理
- 隔离执行

```java
public interface PluginService {
    PluginInfo loadPlugin(Path pluginPath);
    void unloadPlugin(String pluginId);
    void enablePlugin(String pluginId);
    void disablePlugin(String pluginId);
    
    // 生命周期
    void startPlugin(String pluginId);
    void stopPlugin(String pluginId);
    
    // 服务暴露
    <T> T getPluginService(String pluginId, Class<T> serviceClass);
}

public interface PluginActivator {
    void start(BundleContext context);
    void stop(BundleContext context);
}
```

#### 3.2.10 Cron (定时任务服务)

**职责**:
- 分布式任务调度
- 任务执行与监控
- 失败重试与补偿

```java
public interface CronService {
    String schedule(CronJob job);
    void unschedule(String jobId);
    void trigger(String jobId);
    
    // 执行控制
    void pause(String jobId);
    void resume(String jobId);
    
    // 监控
    CronExecution getExecution(String executionId);
    List<CronExecution> getExecutions(String jobId);
}
```

#### 3.2.11 Router (路由服务)

**职责**:
- Agent 实例路由
- 负载均衡
- 流量分配策略

```java
public interface RouterService {
    String route(RoutingRequest request);
    
    // 规则管理
    void addRule(RoutingRule rule);
    void removeRule(String ruleId);
    void updateRule(RoutingRule rule);
    
    // 策略
    void setStrategy(RoutingStrategy strategy);
}
```

---

## 4. 核心接口与 API 设计

### 4.1 API 分层设计

```
┌────────────────────────────────────────────────────────┐
│                   OpenClaw API                         │
├────────────────────────────────────────────────────────┤
│  ┌──────────────────────────────────────────────────┐  │
│  │           Management API (管理接口)              │  │
│  │  /api/v1/agents, /api/v1/skills, /api/v1/tools  │  │
│  └──────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────┐  │
│  │            Runtime API (运行时接口)                │  │
│  │  /api/v1/execute, /api/v1/chat, /api/v1/tasks   │  │
│  └──────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────┐  │
│  │          Channel API (渠道接入接口)               │  │
│  │  /webhook/{channel}, /ws, /api/v1/callback     │  │
│  └──────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────┘
```

### 4.2 核心 API 定义

#### 4.2.1 Agent API

```yaml
# Agent Management
POST   /api/v1/agents                    # 创建 Agent
GET    /api/v1/agents                    # 列表 Agent
GET    /api/v1/agents/{id}               # 获取 Agent 详情
PUT    /api/v1/agents/{id}               # 更新 Agent
DELETE /api/v1/agents/{id}               # 删除 Agent

# Agent Execution  
POST   /api/v1/agents/{id}/execute       # 执行 Agent
POST   /api/v1/agents/{id}/chat          # 对话
GET    /api/v1/agents/{id}/tasks         # 任务列表
GET    /api/v1/tasks/{taskId}            # 任务状态
DELETE /api/v1/tasks/{taskId}            # 取消任务
```

```java
// 请求/响应 DTO
public record AgentCreateRequest(
    String name,
    String description,
    String model,
    List<String> tools,
    List<String> skills,
    Map<String, Object> config
) {}

public record AgentExecuteRequest(
    String agentId,
    String input,
    Map<String, Object> context,
    ExecuteOptions options
) {}

public record AgentResponse(
    String taskId,
    String status,
    String output,
    List<ToolCall> toolCalls,
    Map<String, Object> metadata
) {}
```

#### 4.2.2 Skill API

```yaml
# Skill Management
POST   /api/v1/skills                    # 注册技能
GET    /api/v1/skills                    # 列表技能
GET    /api/v1/skills/{id}               # 获取技能详情
PUT    /api/v1/skills/{id}               # 更新技能
DELETE /api/v1/skills/{id}               # 删除技能
POST   /api/v1/skills/{id}/enable        # 启用技能
POST   /api/v1/skills/{id}/disable       # 禁用技能
POST   /api/v1/skills/{id}/reload        # 重载技能

# Skill Execution
POST   /api/v1/skills/{id}/execute       # 执行技能
GET    /api/v1/skills/match              # 匹配技能
```

#### 4.2.3 Tool API

```yaml
# Tool Management
POST   /api/v1/tools                     # 注册工具
GET    /api/v1/tools                     # 列表工具
GET    /api/v1/tools/{id}                # 获取工具详情
PUT    /api/v1/tools/{id}                # 更新工具
DELETE /api/v1/tools/{id}                # 删除工具

# Tool Execution
POST   /api/v1/tools/{id}/execute        # 执行工具
GET    /api/v1/tools/executions/{id}     # 执行结果
```

#### 4.2.4 Session API

```yaml
# Session Management
POST   /api/v1/sessions                   # 创建会话
GET    /api/v1/sessions                   # 列表会话
GET    /api/v1/sessions/{id}              # 获取会话
PUT    /api/v1/sessions/{id}              # 更新会话
DELETE /api/v1/sessions/{id}              # 关闭会话

# Session Context
GET    /api/v1/sessions/{id}/context     # 获取上下文
PUT    /api/v1/sessions/{id}/context      # 设置上下文
DELETE /api/v1/sessions/{id}/context      # 清除上下文
```

#### 4.2.5 Memory API

```yaml
# Memory Management
POST   /api/v1/memories                   # 保存记忆
GET    /api/v1/memories                   # 查询记忆
GET    /api/v1/memories/search            # 语义搜索
DELETE /api/v1/memories/{id}              # 删除记忆
POST   /api/v1/memories/prune             # 清理记忆

# Memory Stats
GET    /api/v1/memories/stats             # 统计信息
```

#### 4.2.6 Channel API

```yaml
# Channel Management
POST   /api/v1/channels                   # 添加渠道
GET    /api/v1/channels                   # 列表渠道
GET    /api/v1/channels/{id}              # 渠道详情
PUT    /api/v1/channels/{id}              # 更新渠道
DELETE /api/v1/channels/{id}              # 删除渠道

# Channel Webhook
POST   /webhook/{channelType}             # Webhook 接收
GET    /webhook/{channelType}/health       # 健康检查

# Message
GET    /api/v1/channels/{id}/messages     # 消息历史
```

---

## 5. 数据模型设计

### 5.1 数据库概览

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              数据库设计                                       │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐              │
│  │   openclaw      │  │   openclaw      │  │   openclaw      │              │
│  │   -channel      │  │   -session      │  │   -agent        │              │
│  │                 │  │                 │  │                 │              │
│  │ • channels      │  │ • sessions      │  │ • agents        │              │
│  │ • accounts      │  │ • events         │  │ • tasks         │              │
│  │ • messages      │  │ • context       │  │ • executions    │              │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘              │
│                                                                             │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐              │
│  │   openclaw      │  │   openclaw      │  │   openclaw      │              │
│  │   -tool         │  │   -skill        │  │   -memory       │              │
│  │                 │  │                 │  │                 │              │
│  │ • tools         │  │ • skills        │  │ • memories      │              │
│  │ • whitelist    │  │ • executions    │  │ • chunks        │              │
│  │ • executions    │  │ • triggers      │  │ • indexes       │              │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘              │
│                                                                             │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐              │
│  │   openclaw      │  │   openclaw      │  │   openclaw      │              │
│  │   -config       │  │   -plugin       │  │   -cron         │              │
│  │                 │  │                 │  │                 │              │
│  │ • configs       │  │ • plugins       │  │ • cron_jobs     │              │
│  │ • schemas       │  │ • executions    │  │ • executions    │              │
│  │ • history       │  │ • manifest      │  │ • locks         │              │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘              │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 5.2 核心表结构

#### 5.2.1 Channel 模块

```sql
-- 渠道配置表
CREATE TABLE oc_channels (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    channel_type    VARCHAR(50) NOT NULL,           -- discord, telegram, wechat, slack, email
    name            VARCHAR(100) NOT NULL,
    enabled         BOOLEAN DEFAULT true,
    config          JSONB NOT NULL,                 -- 渠道特定配置
    credentials    JSONB,                           -- 加密存储的凭证
    rate_limit      INTEGER DEFAULT 100,           -- 限流阈值
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at     TIMESTAMP,
    
    CONSTRAINT uq_channel_type_name UNIQUE (channel_type, name)
);

-- 渠道账号表
CREATE TABLE oc_channel_accounts (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    channel_id      UUID NOT NULL REFERENCES oc_channels(id),
    account_id      VARCHAR(100) NOT NULL,         -- 渠道方账号ID
    account_name    VARCHAR(100),
    user_id         UUID,                          -- 关联的系统用户
    enabled         BOOLEAN DEFAULT true,
    metadata        JSONB,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT uq_channel_account UNIQUE (channel_id, account_id)
);

-- 消息日志表
CREATE TABLE oc_messages (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    channel_id      UUID NOT NULL REFERENCES oc_channels(id),
    session_id      UUID,                          -- 关联会话
    message_id      VARCHAR(100) NOT NULL,         -- 渠道方消息ID
    parent_id       UUID,                          -- 引用消息
    message_type    VARCHAR(20) NOT NULL,          -- text, image, file, etc.
    content         TEXT,
    metadata        JSONB,
    direction       VARCHAR(10) NOT NULL,          -- inbound, outbound
    status          VARCHAR(20) DEFAULT 'pending', -- pending, sent, failed
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT uq_channel_message UNIQUE (channel_id, message_id)
);

-- 索引
CREATE INDEX idx_messages_session ON oc_messages(session_id);
CREATE INDEX idx_messages_created ON oc_messages(created_at);
CREATE INDEX idx_messages_direction ON oc_messages(direction);
```

#### 5.2.2 Session 模块

```sql
-- 会话表
CREATE TABLE oc_sessions (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_key     VARCHAR(100) NOT NULL,
    user_id         UUID NOT NULL,
    agent_id        UUID,                          -- 绑定的Agent
    channel_id      UUID,                          -- 来源渠道
    status          VARCHAR(20) DEFAULT 'active',  -- active, paused, closed
    context         JSONB DEFAULT '{}',            -- 会话上下文
    metadata        JSONB,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expired_at      TIMESTAMP,                     -- 过期时间
    
    CONSTRAINT uq_session_key UNIQUE (session_key)
);

-- 会话事件表
CREATE TABLE oc_session_events (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id      UUID NOT NULL REFERENCES oc_sessions(id),
    event_type      VARCHAR(50) NOT NULL,          -- created, message, tool_call, error, closed
    event_data      JSONB,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 会话参与者表
CREATE TABLE oc_session_participants (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id      UUID NOT NULL REFERENCES oc_sessions(id),
    participant_type VARCHAR(20) NOT NULL,         -- user, agent, tool
    participant_id  VARCHAR(100) NOT NULL,
    joined_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 索引
CREATE INDEX idx_sessions_user ON oc_sessions(user_id);
CREATE INDEX idx_sessions_agent ON oc_sessions(agent_id);
CREATE INDEX idx_sessions_status ON oc_sessions(status);
CREATE INDEX idx_sessions_expired ON oc_sessions(expired_at);
CREATE INDEX idx_events_session ON oc_session_events(session_id);
```

#### 5.2.3 Agent 模块

```sql
-- Agent 定义表
CREATE TABLE oc_agents (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agent_key       VARCHAR(100) NOT NULL,
    name            VARCHAR(100) NOT NULL,
    description     TEXT,
    model           VARCHAR(50) NOT NULL,          -- gpt-4, claude-3, etc.
    model_config    JSONB DEFAULT '{}',            -- 模型配置
    capabilities    JSONB DEFAULT '[]',           -- 能力列表
    status          VARCHAR(20) DEFAULT 'active', -- active, paused, stopped
    version         INTEGER DEFAULT 1,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at     TIMESTAMP,
    
    CONSTRAINT uq_agent_key UNIQUE (agent_key)
);

-- Agent 工具关联表
CREATE TABLE oc_agent_tools (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agent_id        UUID NOT NULL REFERENCES oc_agents(id),
    tool_id         UUID NOT NULL,
    tool_config     JSONB,
    enabled         BOOLEAN DEFAULT true,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Agent 技能关联表
CREATE TABLE oc_agent_skills (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agent_id        UUID NOT NULL REFERENCES oc_agents(id),
    skill_id        UUID NOT NULL,
    priority        INTEGER DEFAULT 0,
    enabled         BOOLEAN DEFAULT true,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 任务表
CREATE TABLE oc_tasks (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    task_key        VARCHAR(100) NOT NULL,
    agent_id        UUID NOT NULL REFERENCES oc_agents(id),
    session_id      UUID,
    input           TEXT NOT NULL,
    status          VARCHAR(20) DEFAULT 'pending', -- pending, running, completed, failed, cancelled
    output          TEXT,
    error           TEXT,
    metadata        JSONB,
    started_at      TIMESTAMP,
    completed_at    TIMESTAMP,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT uq_task_key UNIQUE (task_key)
);

-- 执行记录表
CREATE TABLE oc_executions (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    task_id         UUID NOT NULL REFERENCES oc_tasks(id),
    execution_type  VARCHAR(50) NOT NULL,          -- llm_call, tool_call, skill_call
    step_index      INTEGER NOT NULL,
    input           JSONB,
    output          JSONB,
    duration_ms     BIGINT,
    token_usage     JSONB,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 索引
CREATE INDEX idx_agents_user ON oc_agents(user_id);
CREATE INDEX idx_tasks_agent ON oc_tasks(agent_id);
CREATE INDEX idx_tasks_status ON oc_tasks(status);
CREATE INDEX idx_executions_task ON oc_executions(task_id);
```

#### 5.2.4 Tool 模块

```sql
-- 工具定义表
CREATE TABLE oc_tools (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tool_key        VARCHAR(100) NOT NULL,
    name            VARCHAR(100) NOT NULL,
    description     TEXT,
    category        VARCHAR(50),                   -- computation, search, file, etc.
    definition      JSONB NOT NULL,                -- 工具定义 schema
    config          JSONB DEFAULT '{}',
    status          VARCHAR(20) DEFAULT 'active',  -- active, paused, stopped
    version         INTEGER DEFAULT 1,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at     TIMESTAMP,
    
    CONSTRAINT uq_tool_key UNIQUE (tool_key)
);

-- 工具白名单表
CREATE TABLE oc_tool_whitelist (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tool_id         UUID NOT NULL REFERENCES oc_tools(id),
    whitelist_type  VARCHAR(20) NOT NULL,          -- user, role, agent
    whitelist_value VARCHAR(100) NOT NULL,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 工具执行日志表
CREATE TABLE oc_tool_executions (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tool_id         UUID NOT NULL REFERENCES oc_tools(id),
    task_id         UUID,
    session_id      UUID,
    request         JSONB NOT NULL,
    response        JSONB,
    status          VARCHAR(20) DEFAULT 'pending', -- pending, success, failed
    error           TEXT,
    duration_ms     BIGINT,
    sandbox_config  JSONB,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 索引
CREATE INDEX idx_tools_category ON oc_tools(category);
CREATE INDEX idx_tool_executions_tool ON oc_tool_executions(tool_id);
CREATE INDEX idx_tool_executions_task ON oc_tool_executions(task_id);
```

#### 5.2.5 Skill 模块

```sql
-- 技能定义表
CREATE TABLE oc_skills (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    skill_key       VARCHAR(100) NOT NULL,
    name            VARCHAR(100) NOT NULL,
    description     TEXT,
    version         VARCHAR(20) NOT NULL,
    definition      JSONB NOT NULL,                -- 技能定义
    metadata        JSONB,                         -- 技能元数据
    status          VARCHAR(20) DEFAULT 'active',  -- active, paused, stopped
    enabled         BOOLEAN DEFAULT true,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at     TIMESTAMP,
    
    CONSTRAINT uq_skill_key UNIQUE (skill_key)
);

-- 技能触发器表
CREATE TABLE oc_skill_triggers (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    skill_id        UUID NOT NULL REFERENCES oc_skills(id),
    trigger_type    VARCHAR(20) NOT NULL,          -- keyword, intent, semantic
    trigger_value   VARCHAR(500) NOT NULL,        -- 触发条件
    priority        INTEGER DEFAULT 0,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 技能执行日志表
CREATE TABLE oc_skill_executions (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    skill_id        UUID NOT NULL REFERENCES oc_skills(id),
    task_id         UUID,
    session_id      UUID,
    input           JSONB NOT NULL,
    output          JSONB,
    status          VARCHAR(20) DEFAULT 'pending',
    error           TEXT,
    duration_ms     BIGINT,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 索引
CREATE INDEX idx_skills_status ON oc_skills(status);
CREATE INDEX idx_triggers_skill ON oc_skill_triggers(skill_id);
CREATE INDEX idx_triggers_value ON oc_skill_triggers(trigger_type, trigger_value);
CREATE INDEX idx_skill_executions_skill ON oc_skill_executions(skill_id);
```

#### 5.2.6 Memory 模块

```sql
-- 记忆表
CREATE TABLE oc_memories (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    memory_key      VARCHAR(100) NOT NULL,
    user_id         UUID NOT NULL,
    session_id      UUID,                          -- 可选关联会话
    memory_type     VARCHAR(20) NOT NULL,          -- short_term, long_term, working
    content         TEXT NOT NULL,
    embedding       vector(1536),                  -- 向量字段 (OpenAI ada-002)
    metadata        JSONB DEFAULT '{}',
    importance      INTEGER DEFAULT 5,             -- 重要性评分 1-10
    access_count    INTEGER DEFAULT 0,
    last_accessed   TIMESTAMP,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT uq_memory_key UNIQUE (memory_key)
);

-- 记忆块表（用于长记忆拆分）
CREATE TABLE oc_memory_chunks (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    memory_id       UUID NOT NULL REFERENCES oc_memories(id),
    chunk_index     INTEGER NOT NULL,
    content         TEXT NOT NULL,
    embedding       vector(1536),
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 记忆索引表
CREATE TABLE oc_memory_indexes (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    memory_id       UUID NOT NULL REFERENCES oc_memories(id),
    index_type      VARCHAR(20) NOT NULL,          -- keyword, semantic, temporal
    index_key       VARCHAR(100) NOT NULL,
    index_value     TEXT,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT uq_memory_index UNIQUE (memory_id, index_type, index_key)
);

-- 索引
CREATE INDEX idx_memories_user ON oc_memories(user_id);
CREATE INDEX idx_memories_type ON oc_memories(memory_type);
CREATE INDEX idx_memories_embedding ON oc_memories USING ivfflat (embedding vector_cosine_ops);
CREATE INDEX idx_chunks_memory ON oc_memory_chunks(memory_id);
CREATE INDEX idx_indexes_key ON oc_memory_indexes(index_type, index_key);
```

#### 5.2.7 Config 模块

```sql
-- 配置表
CREATE TABLE oc_configs (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    config_key      VARCHAR(100) NOT NULL,
    config_value    TEXT NOT NULL,
    value_type      VARCHAR(20) DEFAULT 'string',  -- string, number, boolean, json
    config_type     VARCHAR(20) DEFAULT 'system', -- system, agent, channel, custom
    scope           VARCHAR(50),                   -- 作用域
    schema_id       UUID,                          -- 关联的 Schema
    version         INTEGER DEFAULT 1,
    description     TEXT,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT uq_config_key UNIQUE (config_key)
);

-- 配置 Schema 表
CREATE TABLE oc_config_schemas (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    schema_key      VARCHAR(100) NOT NULL,
    schema_def      JSONB NOT NULL,
    version         VARCHAR(20) NOT NULL,
    description     TEXT,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT uq_schema_key UNIQUE (schema_key)
);

-- 配置历史表
CREATE TABLE oc_config_history (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    config_id       UUID NOT NULL REFERENCES oc_configs(id),
    old_value       TEXT,
    new_value       TEXT NOT NULL,
    change_type     VARCHAR(20) NOT NULL,          -- create, update, delete
    change_reason   TEXT,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by     VARCHAR(100)
);

-- 索引
CREATE INDEX idx_configs_type ON oc_configs(config_type);
CREATE INDEX idx_configs_scope ON oc_configs(scope);
CREATE INDEX idx_config_history_config ON oc_config_history(config_id);
```

#### 5.2.8 Plugin 模块

```sql
-- 插件表
CREATE TABLE oc_plugins (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    plugin_key      VARCHAR(100) NOT NULL,
    name            VARCHAR(100) NOT NULL,
    version         VARCHAR(20) NOT NULL,
    description     TEXT,
    manifest        JSONB NOT NULL,
    jar_path        VARCHAR(500),
    status          VARCHAR(20) DEFAULT 'installed', -- installed, enabled, disabled, error
    loaded_at       TIMESTAMP,
    enabled_at     TIMESTAMP,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT uq_plugin_key UNIQUE (plugin_key)
);

-- 插件执行记录
CREATE TABLE oc_plugin_executions (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    plugin_id       UUID NOT NULL REFERENCES oc_plugins(id),
    execution_type  VARCHAR(50) NOT NULL,
    request         JSONB,
    response        JSONB,
    status          VARCHAR(20) DEFAULT 'pending',
    error           TEXT,
    duration_ms     BIGINT,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 索引
CREATE INDEX idx_plugins_status ON oc_plugins(status);
CREATE INDEX idx_plugin_executions_plugin ON oc_plugin_executions(plugin_id);
```

#### 5.2.9 Cron 模块

```sql
-- 定时任务表
CREATE TABLE oc_cron_jobs (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_key         VARCHAR(100) NOT NULL,
    name            VARCHAR(100) NOT NULL,
    description     TEXT,
    job_type        VARCHAR(20) NOT NULL,          -- http, script, class, flow
    job_config      JSONB NOT NULL,
    cron_expression VARCHAR(50),
    timezone        VARCHAR(50) DEFAULT 'UTC',
    status          VARCHAR(20) DEFAULT 'active',  -- active, paused, stopped
    misfire_policy  VARCHAR(20) DEFAULT 'fire_now', -- fire_now, ignore
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at     TIMESTAMP,
    
    CONSTRAINT uq_job_key UNIQUE (job_key)
);

-- 执行记录表
CREATE TABLE oc_cron_executions (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_id          UUID NOT NULL REFERENCES oc_cron_jobs(id),
    status          VARCHAR(20) NOT NULL,          -- running, success, failed, cancelled
    start_time      TIMESTAMP NOT NULL,
    end_time        TIMESTAMP,
    result          JSONB,
    error           TEXT,
    execution_log   TEXT,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 分布式锁表
CREATE TABLE oc_cron_locks (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    lock_key        VARCHAR(100) NOT NULL,
    lock_holder     VARCHAR(100) NOT NULL,
    lock_time       TIMESTAMP NOT NULL,
    expire_time     TIMESTAMP NOT NULL,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT uq_lock_key UNIQUE (lock_key)
);

-- 索引
CREATE INDEX idx_cron_jobs_status ON oc_cron_jobs(status);
CREATE INDEX idx_cron_executions_job ON oc_cron_executions(job_id);
CREATE INDEX idx_cron_executions_status ON oc_cron_executions(status);
CREATE INDEX idx_cron_locks_expire ON oc_cron_locks(expire_time);
```

#### 5.2.10 Router 模块

```sql
-- 路由表
CREATE TABLE oc_routers (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    router_key      VARCHAR(100) NOT NULL,
    name            VARCHAR(100) NOT NULL,
    description     TEXT,
    strategy        VARCHAR(20) DEFAULT 'default',  -- default, weighted, context
    config          JSONB DEFAULT '{}',
    enabled         BOOLEAN DEFAULT true,
    priority        INTEGER DEFAULT 0,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT uq_router_key UNIQUE (router_key)
);

-- 路由规则表
CREATE TABLE oc_routing_rules (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    router_id       UUID NOT NULL REFERENCES oc_routers(id),
    rule_type       VARCHAR(20) NOT NULL,          -- condition, weight, fallback
    rule_config     JSONB NOT NULL,
    priority        INTEGER DEFAULT 0,
    enabled         BOOLEAN DEFAULT true,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 账号-Agent 映射表
CREATE TABLE oc_account_agent_mappings (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    router_id       UUID NOT NULL REFERENCES oc_routers(id),
    account_id      VARCHAR(100) NOT NULL,
    agent_id        UUID NOT NULL,
    weight          INTEGER DEFAULT 100,
    enabled         BOOLEAN DEFAULT true,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT uq_account_agent UNIQUE (router_id, account_id)
);

-- 索引
CREATE INDEX idx_routers_enabled ON oc_routers(enabled);
CREATE INDEX idx_routing_rules_router ON oc_routing_rules(router_id);
CREATE INDEX idx_account_agent_mappings_agent ON oc_account_agent_mappings(agent_id);
```

---

## 6. 消息队列设计

### 6.1 队列拓扑

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           RabbitMQ 队列设计                                  │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│   ┌─────────────────┐                                                      │
│   │  exchange:      │                                                      │
│   │  openclaw       │                                                      │
│   │  (topic)        │                                                      │
│   └────────┬────────┘                                                      │
│            │                                                                │
│    ┌───────┼───────┬───────────────┬───────────────┐                      │
│    │       │       │               │               │                      │
│    ▼       ▼       ▼               ▼               ▼                      │
│  ┌─────┐ ┌─────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐                   │
│  │msg. │ │msg. │ │ agent.   │ │ tool.    │ │ skill.   │                   │
│  │in   │ │out  │ │ execute  │ │ execute  │ │ execute  │                   │
│  └─────┘ └─────┘ └──────────┘ └──────────┘ └──────────┘                   │
│                                                                             │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐                       │
│  │ session │ │  cron    │ │ callback │ │  system  │                       │
│  │ event   │ │ trigger  │ │          │ │  event   │                       │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘                       │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 6.2 队列定义

| 队列名称 | 交换机 | 路由键 | 描述 |
|---------|-------|--------|------|
| message.inbound | openclaw | message.inbound.# | 接收外部消息 |
| message.outbound | openclaw | message.outbound.# | 发送外部消息 |
| agent.execute | openclaw | agent.execute.# | Agent 执行任务 |
| agent.callback | openclaw | agent.callback.# | Agent 回调结果 |
| tool.execute | openclaw | tool.execute.# | 工具执行 |
| skill.execute | openclaw | skill.execute.# | 技能执行 |
| session.event | openclaw | session.event.# | 会话事件 |
| cron.trigger | openclaw | cron.trigger.# | 定时任务触发 |
| system.notification | openclaw | system.notification.# | 系统通知 |

---

## 7. 安全设计

### 7.1 认证授权

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                            安全架构                                          │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│   ┌─────────────────────────────────────────────────────────────────────┐   │
│   │                        Authentication Flow                          │   │
│   │                                                                     │   │
│   │   Request → JWT Token → Validate → Extract User → SecurityContext  │   │
│   │                                                                     │   │
│   └─────────────────────────────────────────────────────────────────────┘   │
│                                                                             │
│   ┌─────────────────────────────────────────────────────────────────────┐   │
│   │                        Authorization Flow                           │   │
│   │                                                                     │   │
│   │   Resource → Check Permission → Role → Resource Policy → Allow    │   │
│   │                                                                     │   │
│   └─────────────────────────────────────────────────────────────────────┘   │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 7.2 安全组件

```java
// JWT Token Provider
public interface JwtTokenProvider {
    String generateToken(UserDetails user, Duration validity);
    boolean validateToken(String token);
    Claims getClaims(String token);
    String getUserId(String token);
}

// Permission Checker
public interface PermissionChecker {
    boolean hasPermission(String userId, String resource, String action);
    boolean hasRole(String userId, String role);
    List<String> getPermissions(String userId);
}

// Tool Security
public interface ToolSecurityManager {
    boolean isToolAllowed(String userId, String toolId);
    boolean validateParameters(String toolId, Map<String, Object> params);
    void recordToolExecution(String userId, String toolId, ToolResult result);
}
```

---

## 8. 部署架构

### 8.1 生产环境部署

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         生产环境部署架构                                      │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│                          ┌──────────────┐                                   │
│                          │   Load       │                                   │
│                          │   Balancer   │                                   │
│                          └──────┬───────┘                                   │
│                                 │                                           │
│                    ┌────────────┼────────────┐                              │
│                    ▼            ▼            ▼                              │
│              ┌─────────┐  ┌─────────┐  ┌─────────┐                          │
│              │Gateway 1│  │Gateway 2│  │Gateway 3│    Spring Cloud            │
│              │ Pod     │  │ Pod     │  │ Pod     │    Gateway                 │
│              └────┬────┘  └────┬────┘  └────┬────┘                          │
│                   │            │            │                                │
│    ┌──────────────┼────────────┼────────────┼──────────────┐                │
│    ▼              ▼            ▼            ▼              ▼                │
│ ┌────────┐  ┌────────┐  ┌────────┐  ┌────────┐      ┌────────┐              │
│ │Channel │  │ Agent  │  │ Skill  │  │ Memory │  ... │ Router │             │
│ │ Service│  │ Service│  │ Service│  │ Service│      │ Service│             │
│ │ Pod x2 │  │ Pod x3 │  │ Pod x2 │  │ Pod x2 │      │ Pod x2 │             │
│ └────────┘  └────────┘  └────────┘  └────────┘      └────────┘              │
│                                                                      │
│ ┌────────────────────────────────────────────────────────────────────┐      │
│ │                        Kubernetes / Docker                        │      │
│ │                  (Service Discovery, Load Balancing)              │      │
│ └────────────────────────────────────────────────────────────────────┘      │
│                                                                      │
│ ┌────────────┐ ┌────────────┐ ┌────────────┐ ┌────────────┐          │
│ │ PostgreSQL │ │   Redis    │ │  Milvus    │ │ RabbitMQ   │          │
│ │  Primary   │ │  Cluster   │ │  Cluster   │ │  Cluster   │          │
│ │  +Replica  │ │            │ │            │ │            │          │
│ └────────────┘ └────────────┘ └────────────┘ └────────────┘          │
│                                                                      │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 8.2 基础设施要求

| 组件 | 生产环境配置 | 开发环境配置 |
|------|-------------|-------------|
| PostgreSQL | 主从复制, 3节点 | 单节点 |
| Redis | Cluster 6节点 | 单节点 |
| Milvus | Cluster 3节点 | 单节点 |
| RabbitMQ | Cluster 3节点 | 单节点 |
| Nacos | Cluster 3节点 | 单节点 |
| Gateway | 3+ 节点 | 1节点 |
| Service | 2+ 节点 | 1节点 |

---

## 9. 开发规范

### 9.1 代码组织

```java
// 模块包结构
com.openclaw.{module}
├── {Module}Application.java        # 启动类
├── config/                          # 配置类
├── controller/                     # REST控制器
├── service/                         # 服务接口
│   ├── impl/                        # 服务实现
│   └── {Service}.java
├── repository/                     # 数据访问
├── domain/                          # 领域模型
├── dto/                            # 数据传输对象
├── vo/                             # 视图对象
├── converter/                      # 转换器
├── filter/                         # 过滤器
├── interceptor/                    # 拦截器
└── exception/                      # 异常定义
```

### 9.2 接口规范

```java
// RESTful 接口规范
public interface RestApiConstants {
    String API_V1 = "/api/v1";
    String CRUD_CREATE = "POST";
    String CRUD_READ = "GET";
    String CRUD_UPDATE = "PUT";
    String CRUD_DELETE = "DELETE";
    
    // 分页参数
    String PAGE_PARAM = "page";
    String SIZE_PARAM = "size";
    String SORT_PARAM = "sort";
    
    // 响应包装
    String DATA_FIELD = "data";
    String CODE_FIELD = "code";
    String MESSAGE_FIELD = "message";
    String PAGE_FIELD = "page";
}

// 统一响应格式
public record ApiResponse<T>(
    int code,
    String message,
    T data,
    PageInfo page
) {
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(200, "success", data, null);
    }
    
    public static <T> ApiResponse<T> fail(int code, String message) {
        return new ApiResponse<>(code, message, null, null);
    }
}
```

---

## 10. 总结

### 10.1 架构特点

1. **微服务架构**: 12个独立服务模块，每个模块职责单一
2. **云原生设计**: 基于 Spring Cloud，与 Kubernetes 无缝集成
3. **AI 优先**: 原生支持 Spring AI，多模型统一接口
4. **事件驱动**: 基于 RabbitMQ 的异步消息架构
5. **可观测性**: 完整的监控、日志、链路追踪支持

### 10.2 后续工作

1. 实现各模块的 Starter 代码生成
2. 完善单元测试和集成测试
3. 开发示例项目和最佳实践
4. 编写部署脚本和运维手册
5. 建立 CI/CD 流水线

---

## 附录

### A. 技术选型理由

| 技术 | 选型理由 |
|------|---------|
| Spring Boot 3.2 | Java 21 支持，虚拟线程，性能提升 |
| Spring Cloud Gateway | 响应式网关，集成安全、限流 |
| Spring AI | 统一 AI 模型接口，支持主流 LLM |
| MyBatis-Plus | 快速 CRUD，强大的插件机制 |
| PostgreSQL | JSONB 支持，丰富的数据类型 |
| Redis/Redisson | 分布式锁，缓存，延迟队列 |
| Milvus | 高性能向量检索，成熟稳定 |
| RabbitMQ | 可靠的消息传递，完善的路由 |
| Nacos | 配置中心+服务发现一体化 |

### B. 参考资料

- Spring Boot 3.2 Documentation
- Spring Cloud 2023 Architecture
- Spring AI Reference Documentation
- PostgreSQL JSONB Best Practices
- Milvus Vector Database Guide

---

*本文档将持续更新和完善*