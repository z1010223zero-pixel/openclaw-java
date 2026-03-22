package com.openclaw.common.mq;

/**
 * RabbitMQ 交换机常量定义
 */
public final class ExchangeConstants {
    
    private ExchangeConstants() {}
    
    // 直接交换机
    public static final String DIRECT_EXCHANGE = "openclaw.direct";
    
    // 主题交换机
    public static final String TOPIC_EXCHANGE = "openclaw.topic";
    
    // 扇形交换机（广播）
    public static final String FANOUT_EXCHANGE = "openclaw.fanout";
    
    // 延迟交换机
    public static final String DELAYED_EXCHANGE = "openclaw.delayed";
    
    // 死信交换机
    public static final String DLX_EXCHANGE = "openclaw.dlx";
}