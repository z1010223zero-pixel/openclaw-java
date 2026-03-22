# 1. Maven多模块项目完整目录树

```
openclaw-java/
├── pom.xml                                    # 父POM
├── openclaw-common/                           # 公共模块
│   ├── pom.xml
│   └── src/main/java/com/openclaw/common/
│       ├── constant/
│       │   ├── CommonConstants.java
│       │   ├── ServiceConstants.java
│       │   ├── MessageConstants.java
│       │   └── AgentConstants.java
│       ├── enums/
│       │   ├── ResultCode.java
│       │   ├── ChannelType.java
│       │   ├── MessageType.java
│       │   ├── AgentStatus.java
│       │   ├── ToolStatus.java
│       │   ├── SkillStatus.java
│       │   ├── SessionStatus.java
│       │   └── MemoryType.java
│       ├── exception/
│       │   ├── BaseException.java
│       │   ├── BusinessException.java
│       │   ├── SystemException.java
│       │   ├── ValidationException.java
│       │   ├── ChannelException.java
│       │   ├── AgentException.java
│       │   ├── ToolException.java
│       │   └── GlobalExceptionHandler.java
│       ├── result/
│       │   ├── Result.java
│       │   ├── PageResult.java
│       │   └── ResultBuilder.java
│       ├── entity/
│       │   ├── BaseEntity.java
│       │   ├── BaseEntityWithDelete.java
│       │   └── AuditableEntity.java
│       ├── dto/
│       │   ├── MessagePayload.java
│       │   ├── ChannelMessage.java
│       │   ├── AgentRequest.java
│       │   ├── AgentResponse.java
│       │   ├── ToolCall.java
│       │   ├── ToolResult.java
│       │   ├── MemoryRecord.java
│       │   ├── MemoryQuery.java
│       │   ├── SessionContext.java
│       │   └── SkillMatch.java
│       ├── util/
│       │   ├── JsonUtils.java
│       │   ├── DateUtils.java
│       │   ├── StringUtils.java
│       │   ├── ValidationUtils.java
│       │   ├── EncryptUtils.java
│       │   └── IdGenerator.java
│       └── annotation/
│           ├── Loggable.java
│           ├── RateLimit.java
│           └── RequiresPermission.java
│
├── openclaw-gateway/                          # 网关服务
│   ├── pom.xml
│   └── src/main/java/com/openclaw/gateway/
│       ├── OpenclawGatewayApplication.java
│       ├── config/
│       │   ├── GatewayConfig.java
│       │   ├── CorsConfig.java
│       │   ├── RateLimitConfig.java
│       │   ├── JwtAuthConfig.java
│       │   └── SwaggerConfig.java
│       ├── filter/
│       │   ├── AuthGlobalFilter.java
│       │   ├── RateLimitFilter.java
│       │   ├── RequestLogFilter.java
│       │   ├── TraceIdFilter.java
│       │   └── BlacklistFilter.java
│       ├── handler/
│       │   ├── GlobalExceptionHandler.java
│       │   ├── FallbackHandler.java
│       │   └── OAuth2SuccessHandler.java
│       ├── route/
│       │   ├── DynamicRouteService.java
│       │   └── RouteDefinitionLocator.java
│       └── security/
│           ├── JwtTokenProvider.java
│           ├── SecurityContextRepository.java
│           └── AuthenticationConverter.java
│
├── openclaw-channel/                          # 渠道服务
│   ├── pom.xml
│   └── src/main/java/com/openclaw/channel/
│       ├── OpenclawChannelApplication.java
│       ├── controller/
│       │   ├── ChannelController.java
│       │   ├── WebhookController.java
│       │   └── HealthController.java
│       ├── service/
│       │   ├── ChannelService.java
│       │   ├── ChannelAdapterRegistry.java
│       │   ├── MessageDispatcher.java
│       │   ├── impl/
│       │   │   ├── ChannelServiceImpl.java
│       │   │   ├── ChannelAdapterRegistryImpl.java
│       │   │   └── MessageDispatcherImpl.java
│       │   └── adapter/
│       │       ├── ChannelAdapter.java
│       │       ├── AbstractChannelAdapter.java
│       │       ├── discord/DiscordAdapter.java
│       │       ├── telegram/TelegramAdapter.java
│       │       ├── wechat/WechatAdapter.java
│       │       ├── slack/SlackAdapter.java
│       │       ├── email/EmailAdapter.java
│       │       ├── webhook/WebhookAdapter.java
│       │       └── sms/SmsAdapter.java
│       ├── repository/
│       │   ├── ChannelConfigRepository.java
│       │   ├── ChannelAccountRepository.java
│       │   └── MessageLogRepository.java
│       └── domain/
│           ├── ChannelConfig.java
│           ├── ChannelAccount.java
│           ├── MessageLog.java
│           └── ChannelStatus.java
│
├── openclaw-session/                          # 会话服务
│   ├── pom.xml
│   └── src/main/java/com/openclaw/session/
│       ├── OpenclawSessionApplication.java
│       ├── controller/
│       │   ├── SessionController.java
│       │   └── SessionAdminController.java
│       ├── service/
│       │   ├── SessionService.java
│       │   ├── SessionStateManager.java
│       │   ├── SessionTimeoutManager.java
│       │   └── impl/
│       │       ├── SessionServiceImpl.java
│       │       ├── SessionStateManagerImpl.java
│       │       └── SessionTimeoutManagerImpl.java
│       └── domain/
│           ├── Session.java
│           ├── SessionEvent.java
│           ├── SessionContext.java
│           └── SessionParticipant.java
│
├── openclaw-agent/                            # Agent服务
│   ├── pom.xml
│   └── src/main/java/com/openclaw/agent/
│       ├── OpenclawAgentApplication.java
│       ├── controller/
│       │   ├── AgentController.java
│       │   └── AgentAdminController.java
│       ├── service/
│       │   ├── AgentService.java
│       │   ├── AgentOrchestrator.java
│       │   ├── AgentReasoningEngine.java
│       │   ├── AgentExecutor.java
│       │   ├── ai/
│       │   │   ├── AIProvider.java
│       │   │   ├── OpenAIProvider.java
│       │   │   ├── ClaudeProvider.java
│       │   │   └── AIProviderFactory.java
│       │   └── context/
│       │       ├── ContextBuilder.java
│       │       └── ContextCompressor.java
│       └── domain/
│           ├── Agent.java
│           ├── AgentTask.java
│           ├── AgentExecution.java
│           ├── AgentConfig.java
│           ├── AgentCapability.java
│           └── AgentModel.java
│
├── openclaw-tool/                             # 工具服务
│   ├── pom.xml
│   └── src/main/java/com/openclaw/tool/
│       ├── OpenclawToolApplication.java
│       ├── controller/
│       │   ├── ToolController.java
│       │   └── ToolExecuteController.java
│       ├── service/
│       │   ├── ToolService.java
│       │   ├── ToolRegistry.java
│       │   ├── ToolExecutor.java
│       │   ├── ToolWhitelistService.java
│       │   ├── ToolSandboxService.java
│       │   ├── impl/
│       │   │   ├── ToolServiceImpl.java
│       │   │   ├── ToolRegistryImpl.java
│       │   │   ├── ToolExecutorImpl.java
│       │   │   └── ToolSandboxServiceImpl.java
│       │   └── sandbox/
│       │       ├── SandboxExecutor.java
│       │       ├── DockerSandbox.java
│       │       └── ProcessSandbox.java
│       └── domain/
│           ├── Tool.java
│           ├── ToolWhitelist.java
│           ├── ToolExecution.java
│           ├── ToolPolicy.java
│           └── ToolParameter.java
│
├── openclaw-skill/                            # 技能服务
│   ├── pom.xml
│   └── src/main/java/com/openclaw/skill/
│       ├── OpenclawSkillApplication.java
│       ├── controller/
│       │   ├── SkillController.java
│       │   └── SkillMatchController.java
│       ├── service/
│       │   ├── SkillService.java
│       │   ├── SkillParser.java
│       │   ├── SkillMatcher.java
│       │   ├── impl/
│       │   │   ├── SkillServiceImpl.java
│       │   │   ├── SkillParserImpl.java
│       │   │   └── SkillMatcherImpl.java
│       │   └── parser/
│       │       ├── SkillMdParser.java
│       │       └── SkillMetadataExtractor.java
│       └── domain/
│           ├── Skill.java
│           ├── SkillMetadata.java
│           ├── SkillExecution.java
│           └── SkillTrigger.java
│
├── openclaw-memory/                           # 记忆服务
│   ├── pom.xml
│   └── src/main/java/com/openclaw/memory/
│       ├── OpenclawMemoryApplication.java
│       ├── controller/
│       │   ├── MemoryController.java
│       │   └── MemoryQueryController.java
│       ├── service/
│       │   ├── MemoryService.java
│       │   ├── MemoryStorageService.java
│       │   ├── MemoryQueryService.java
│       │   ├── MemoryIndexService.java
│       │   ├── impl/
│       │   │   ├── MemoryServiceImpl.java
│       │   │   ├── MemoryStorageServiceImpl.java
│       │   │   ├── MemoryQueryServiceImpl.java
│       │   │   └── MemoryIndexServiceImpl.java
│       │   └── vector/
│       │       ├── VectorStore.java
│       │       ├── MilvusVectorStore.java
│       │       └── EmbeddingService.java
│       └── domain/
│           ├── Memory.java
│           ├── MemoryChunk.java
│           ├── MemoryIndex.java
│           └── MemoryMetadata.java
│
├── openclaw-config/                           # 配置服务
│   ├── pom.xml
│   └── src/main/java/com/openclaw/config/
│       ├── OpenclawConfigApplication.java
│       ├── controller/
│       │   ├── ConfigController.java
│       │   └── SchemaController.java
│       ├── service/
│       │   ├── ConfigService.java
│       │   ├── SchemaValidator.java
│       │   ├── ConfigReloadService.java
│       │   ├── impl/
│       │   │   ├── ConfigServiceImpl.java
│       │   │   └── SchemaValidatorImpl.java
│       │   └── nacos/
│       │       ├── NacosConfigClient.java
│       │       └── NacosConfigListener.java
│       └── domain/
│           ├── Config.java
│           ├── ConfigHistory.java
│           └── Schema.java
│
├── openclaw-plugin/                           # 插件服务
│   ├── pom.xml
│   └── src/main/java/com/openclaw/plugin/
│       ├── OpenclawPluginApplication.java
│       ├── controller/
│       │   ├── PluginController.java
│       │   └── PluginInstallController.java
│       ├── service/
│       │   ├── PluginService.java
│       │   ├── PluginLoader.java
│       │   ├── PluginLifecycleService.java
│       │   ├── impl/
│       │   │   ├── PluginServiceImpl.java
│       │   │   ├── PluginLoaderImpl.java
│       │   │   └── PluginLifecycleServiceImpl.java
│       │   └── spi/
│       │       ├── PluginRegistry.java
│       │       ├── PluginClassLoader.java
│       │       └── PluginActivator.java
│       └── domain/
│           ├── Plugin.java
│           ├── PluginExecution.java
│           └── PluginManifest.java
│
├── openclaw-cron/                             # 定时任务服务
│   ├── pom.xml
│   └── src/main/java/com/openclaw/cron/
│       ├── OpenclawCronApplication.java
│       ├── controller/
│       │   ├── CronController.java
│       │   └── CronExecuteController.java
│       ├── service/
│       │   ├── CronService.java
│       │   ├── CronScheduler.java
│       │   ├── CronExecutor.java
│       │   ├── impl/
│       │   │   ├── CronServiceImpl.java
│       │   │   ├── CronSchedulerImpl.java
│       │   │   └── CronExecutorImpl.java
│       │   └── xxljob/
│       │       ├── XxlJobConfig.java
│       │       ├── XxlJobExecutor.java
│       │       └── XxlJobHandler.java
│       └── domain/
│           ├── CronJob.java
│           ├── CronExecution.java
│           └── CronTrigger.java
│
└── openclaw-router/                           # 路由服务
    ├── pom.xml
    └── src/main/java/com/openclaw/router/
        ├── OpenclawRouterApplication.java
        ├── controller/
        │   ├── RouterController.java
        │   └── RoutingRuleController.java
        ├── service/
        │   ├── RouterService.java
        │   ├── RoutingRuleService.java
        │   ├── RoutingMatcher.java
        │   ├── impl/
        │   │   ├── RouterServiceImpl.java
        │   │   ├── RoutingRuleServiceImpl.java
        │   │   └── RoutingMatcherImpl.java
        │   └── strategy/
        │       ├── RoutingStrategy.java
        │       ├── DefaultRoutingStrategy.java
        │       ├── WeightedRoutingStrategy.java
        │       └── ContextRoutingStrategy.java
        └── domain/
            ├── Router.java
            ├── RoutingRule.java
            ├── AccountAgentMapping.java
            └── RoutingCondition.java
```

## 模块说明

### 1. openclaw-common (公共模块)
- constant: 常量定义
- enums: 枚举类型
- exception: 异常体系
- result: 统一响应结果
- entity: 基础实体类
- dto: 数据传输对象
- util: 工具类
- annotation: 自定义注解

### 2. openclaw-gateway (网关服务)
- config: 网关配置、跨域、限流、JWT认证、Swagger
- filter: 认证、限流、日志、链路追踪、黑名单过滤器
- handler: 异常处理、降级处理、OAuth2成功处理
- route: 动态路由服务
- security: JWT Token提供者、安全上下文

### 3. openclaw-channel (渠道服务)
- controller: 渠道管理、Webhook、健康检查
- service: 渠道服务、适配器注册、消息分发
- adapter: 各渠道适配器(Discord、Telegram、微信、Slack、邮件、Webhook、短信)
- repository: 渠道配置、账号、消息日志
- domain: 渠道配置、账号、消息日志领域模型

### 4. openclaw-session (会话服务)
- controller: 会话管理、会话管理后台
- service: 会话服务、状态管理、超时管理、消息队列
- repository: 会话、事件、上下文
- domain: 会话、事件、上下文、参与者领域模型

### 5. openclaw-agent (Agent服务)
- controller: Agent管理、任务管理、管理后台
- service: Agent服务、编排器、推理引擎、执行器、上下文管理
- ai: AI提供者(OpenAI、Claude、Gemini)、工厂
- context: 上下文构建、压缩
- repository: Agent、任务、执行、配置
- domain: Agent、任务、执行、配置、能力、模型

### 6. openclaw-tool (工具服务)
- controller: 工具管理、执行、管理后台
- service: 工具服务、注册、执行器，白名单、沙箱、策略
- sandbox: 沙箱执行器(Docker、进程)
- repository: 工具，白名单、执行、策略
- domain: 工具，白名单、执行、策略、参数、分类

### 7. openclaw-skill (技能服务)
- controller: 技能管理、匹配、管理后台
- service: 技能服务、解析器、匹配器、执行器、缓存
- parser: SKILL.md解析、元数据提取
- repository: 技能、执行、依赖
- domain: 技能、元数据、执行、依赖、触发器、参数

### 8. openclaw-memory (记忆服务)
- controller: 记忆管理、查询、管理后台
- service: 记忆服务、存储、查询、索引、压缩
- vector: 向量存储、Milvus、嵌入服务
- search: 混合搜索、语义搜索、关键词搜索
- repository: 记忆、块、索引
- domain: 记忆、块、索引、元数据、查询

### 9. openclaw-config (配置服务)
- controller: 配置管理、Schema验证、管理后台
- service: 配置服务、Schema验证、热加载、监听
- nacos: Nacos配置客户端、监听器
- repository: 配置、历史、Schema
- domain: 配置、历史、Schema、审计

### 10. openclaw-plugin (插件服务)
- controller: 插件管理、安装、管理后台
- service: 插件服务、加载器、生命周期、依赖、安全
- spi: 插件注册、类加载器、激活器
- repository: 插件、执行、依赖
- domain: 插件、执行、依赖、清单、权限

### 11. openclaw-cron (定时任务服务)
- controller: 定时任务管理、执行、管理后台
- service: 定时任务服务、调度器、执行器、分布式锁
- xxljob: XXL-Job配置、执行器、处理器
- repository: 任务、执行、锁
- domain: 任务、执行、锁、触发器

### 12. openclaw-router (路由服务)
- controller: 路由管理、规则管理、管理后台
- service: 路由服务、规则服务、匹配器、优先级
- strategy: 路由策略(默认、加权、上下文)
- repository: 路由、规则、账号映射、历史
- domain: 路由、规则、账号映射、历史、条件
