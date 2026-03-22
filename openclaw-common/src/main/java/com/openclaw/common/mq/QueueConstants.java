package com.openclaw.common.mq;

/**
 * RabbitMQ 队列常量定义
 */
public final class QueueConstants {
    
    private QueueConstants() {}
    
    // Agent 相关队列
    public static final String AGENT_TASK_QUEUE = "openclaw.agent.task";
    public static final String AGENT_RESULT_QUEUE = "openclaw.agent.result";
    
    // Channel 相关队列
    public static final String CHANNEL_INBOUND_QUEUE = "openclaw.channel.inbound";
    public static final String CHANNEL_OUTBOUND_QUEUE = "openclaw.channel.outbound";
    
    // Session 相关队列
    public static final String SESSION_EVENT_QUEUE = "openclaw.session.event";
    
    // Memory 相关队列
    public static final String MEMORY_STORE_QUEUE = "openclaw.memory.store";
    public static final String MEMORY_QUERY_QUEUE = "openclaw.memory.query";
    
    // Tool 相关队列
    public static final String TOOL_EXECUTE_QUEUE = "openclaw.tool.execute";
    public static final String TOOL_RESULT_QUEUE = "openclaw.tool.result";
    
    // Skill 相关队列
    public static final String SKILL_MATCH_QUEUE = "openclaw.skill.match";
    public static final String SKILL_EXECUTE_QUEUE = "openclaw.skill.execute";
    
    // 死信队列
    public static final String DLQ_PREFIX = "openclaw.dlq.";
}