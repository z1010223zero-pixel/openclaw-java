package com.openclaw.common.annotation;

import java.lang.annotation.*;

/**
 * Annotation for rate limiting
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {

    /**
     * Maximum requests allowed
     */
    int value() default 100;

    /**
     * Time window in seconds
     */
    int timeWindow() default 60;

    /**
     * Rate limit key (SpEL expression supported)
     */
    String key() default "";

    /**
     * Custom error message
     */
    String message() default "Rate limit exceeded";
}
