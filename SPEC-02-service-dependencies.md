# 3. 每个服务的依赖列表

## 3.1 openclaw-common (公共模块)
- spring-boot-starter-web
- spring-boot-starter-validation
- spring-boot-starter-data-redis
- spring-boot-starter-amqp
- jackson-datatype-jsr310
- jakarta.validation-api
- hibernate-validator
- jjwt-api / jjwt-impl / jjwt-jackson
- guava, hutool-all, commons-lang3
- springdoc-openapi-starter-webmvc-ui
- micrometer-core, micrometer-registry-prometheus

## 3.2 openclaw-gateway (网关服务)
- spring-boot-starter-webflux
- spring-cloud-starter-gateway
- spring-cloud-starter-loadbalancer
- resilience4j-spring-boot3
- spring-boot-starter-data-redis-reactive
- spring-boot-starter-security
- jjwt-api / jjwt-impl / jjwt-jackson
- springdoc-openapi-starter-gateway

## 3.3 openclaw-channel (渠道服务)
- spring-boot-starter-web
- spring-boot-starter-webflux
- spring-boot-starter-amqp
- spring-boot-starter-data-redis
- spring-boot-starter-validation
- mybatis-plus-spring-boot3-starter
- postgresql
- druid-spring-boot-3-starter
- flyway-core + flyway-database-postgresql
- spring-ai-openai-spring-boot-starter
- jakarta.mail (邮件)
- okhttp (HTTP客户端)
- springdoc-openapi-starter-webmvc-ui

## 3.4 openclaw-session (会话服务)
- spring-boot-starter-web
- spring-boot-starter-data-redis
- spring-boot-starter-amqp
- mybatis-plus-spring-boot3-starter
- postgresql
- druid-spring-boot-3-starter
- flyway-core
- redisson-spring-boot-starter
- spring-boot-starter-actuator
- springdoc-openapi-starter-webmvc-ui

## 3.5 openclaw-agent (Agent服务)
- spring-boot-starter-web
- spring-boot-starter-amqp
- spring-boot-starter-data-redis
- mybatis-plus-spring-boot3-starter
- postgresql
- druid-spring-boot-3-starter
- flyway-core
- spring-ai-openai-spring-boot-starter
- spring-ai-anthropic-spring-boot-starter
- spring-ai-google-genai-spring-boot-starter
- spring-ai-milvus-store
- redisson-spring-boot-starter
- reactor-core
- springdoc-openapi-starter-webmvc-ui

## 3.6 openclaw-tool (工具服务)
- spring-boot-starter-web
- spring-boot-starter-amqp
- spring-boot-starter-data-redis
- mybatis-plus-spring-boot3-starter
- postgresql
- druid-spring-boot-3-starter
- flyway-core
- redisson-spring-boot-starter
- docker-java (沙箱)
- jshell-api (脚本执行)
- springdoc-openapi-starter-webmvc-ui

## 3.7 openclaw-skill (技能服务)
- spring-boot-starter-web
- spring-boot-starter-data-redis
- mybatis-plus-spring-boot3-starter
- postgresql
- druid-spring-boot-3-starter
- flyway-core
- spring-ai-openai-spring-boot-starter
- commonmark (Markdown解析)
- redisson-spring-boot-starter
- springdoc-openapi-starter-webmvc-ui

## 3.8 openclaw-memory (记忆服务)
- spring-boot-starter-web
- spring-boot-starter-data-redis
- mybatis-plus-spring-boot3-starter
- postgresql
- druid-spring-boot-3-starter
- flyway-core
- milvus-sdk-java
- spring-ai-openai-spring-boot-starter
- spring-ai-embedding-stores
- redisson-spring-boot-starter
- springdoc-openapi-starter-webmvc-ui

## 3.9 openclaw-config (配置服务)
- spring-boot-starter-web
- spring-boot-starter-data-redis
- mybatis-plus-spring-boot3-starter
- postgresql
- druid-spring-boot-3-starter
- flyway-core
- nacos-client
- spring-cloud-starter-alibaba-nacos-config
- spring-cloud-starter-alibaba-nacos-discovery
- json-schema-validator
- spring-cloud-starter-bus-amqp
- redisson-spring-boot-starter
- springdoc-openapi-starter-webmvc-ui

## 3.10 openclaw-plugin (插件服务)
- spring-boot-starter-web
- spring-boot-starter-amqp
- spring-boot-starter-data-redis
- mybatis-plus-spring-boot3-starter
- postgresql
- druid-spring-boot-3-starter
- flyway-core
- spring-plugin-core
- classgraph (插件扫描)
- redisson-spring-boot-starter
- springdoc-openapi-starter-webmvc-ui

## 3.11 openclaw-cron (定时任务服务)
- spring-boot-starter-web
- spring-boot-starter-amqp
- spring-boot-starter-data-redis
- mybatis-plus-spring-boot3-starter
- postgresql
- druid-spring-boot-3-starter
- flyway-core
- xxl-job-core
- redisson-spring-boot-starter
- quartz-scheduler (备选)
- spring-boot-starter-actuator
- springdoc-openapi-starter-webmvc-ui

## 3.12 openclaw-router (路由服务)
- spring-boot-starter-web
- spring-boot-starter-data-redis
- mybatis-plus-spring-boot3-starter
- postgresql
- druid-spring-boot-3-starter
- flyway-core
- redisson-spring-boot-starter
- re2j (正则优化)
- springdoc-openapi-starter-webmvc-ui

## 版本汇总

| 类别 | 依赖 | 版本 |
|------|------|------|
| 框架 | spring-boot-starter | 3.2.5 |
| 微服务 | spring-cloud-starter-gateway | 2023.0.1 |
| 数据库 | mybatis-plus-spring-boot3-starter | 3.5.6 |
| 数据库 | postgresql | 42.7.3 |
| 缓存 | redisson-spring-boot-starter | 3.28.0 |
| AI | spring-ai-openai-spring-boot-starter | 1.0.0-M4 |
| 向量库 | milvus-sdk-java | 2.4.1 |
| 配置中心 | nacos-client | 2.3.2 |
| 任务调度 | xxl-job-core | 2.4.0 |
| 工具 | hutool-all | 5.8.27 |
| 文档 | springdoc-openapi-starter-webmvc-ui | 2.5.0 |
