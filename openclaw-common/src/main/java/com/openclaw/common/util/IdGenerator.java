package com.openclaw.common.util;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;

import java.util.UUID;

/**
 * ID generation utilities
 */
public final class IdGenerator {

    private static final Snowflake SNOWFLAKE = IdUtil.getSnowflake(1, 1);

    private IdGenerator() {}

    /**
     * Generate a UUID
     */
    public static String uuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * Generate a Snowflake ID
     */
    public static long nextId() {
        return SNOWFLAKE.nextId();
    }

    /**
     * Generate a Snowflake ID as string
     */
    public static String nextIdStr() {
        return String.valueOf(SNOWFLAKE.nextId());
    }

    /**
     * Generate a simple ID (8 chars)
     */
    public static String simpleId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
