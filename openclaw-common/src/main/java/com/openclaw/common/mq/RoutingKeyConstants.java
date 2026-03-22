package com.openclaw.common.mq;

/**
 * RabbitMQ 路由键常量定义
 */
public final class RoutingKeyConstants {
    
    private RoutingKeyConstants() {}
    
    // Agent 路由键
    public static final String AGENT_TASK = "agent.task";
    public static final String AGENT_RESULT = "agent.result";
    
    // Channel 路由键
    public static final String CHANNEL_INBOUND = "channel.inbound";
    public static final String CHANNEL_OUTBOUND = "channel.outbound";
    
    // Session 路由键
    public static final String SESSION_EVENT = "session.event";
    
    // Memory 路由键
    public static final String MEMORY_STORE = "memory.store";
    public static final String MEMORY_QUERY = "memory.query";
    
    // Tool 路由键
    public static final String TOOL_EXECUTE = "tool.execute";
    public static final String TOOL_RESULT = "tool.result";
    
    // Skill 路由键
    public static final String SKILL_MATCH = "skill.match";
    public static final String SKILL_EXECUTE = "skill.execute";
    
    // 通配符路由键
    public static final String ALL = "#";
    public static final String AGENT_ALL = "agent.#";
    public static final String CHANNEL_ALL = "channel.#";
    public static final String SESSION_ALL = "session.#";
}