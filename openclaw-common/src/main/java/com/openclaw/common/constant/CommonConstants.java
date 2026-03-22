package com.openclaw.common.constant;

/**
 * Common constants used across the application
 */
public final class CommonConstants {

    private CommonConstants() {}

    // System
    public static final String SYSTEM = "system";
    public static final String DEFAULT = "default";

    // Status
    public static final String STATUS_ACTIVE = "active";
    public static final String STATUS_INACTIVE = "inactive";
    public static final String STATUS_DELETED = "deleted";
    public static final String STATUS_PENDING = "pending";

    // Pagination
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    // Cache
    public static final String CACHE_PREFIX = "openclaw:";
    public static final long DEFAULT_CACHE_TTL = 3600L;

    // Message
    public static final int MAX_MESSAGE_LENGTH = 10000;
    public static final int MAX_CONTEXT_LENGTH = 8000;

    // Date formats
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String TIME_FORMAT = "HH:mm:ss";
}
