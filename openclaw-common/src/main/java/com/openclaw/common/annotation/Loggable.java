package com.openclaw.common.annotation;

import java.lang.annotation.*;

/**
 * Annotation for logging method execution
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Loggable {

    /**
     * Operation description
     */
    String value() default "";

    /**
     * Whether to log method parameters
     */
    boolean logParams() default true;

    /**
     * Whether to log method result
     */
    boolean logResult() default true;

    /**
     * Whether to log execution time
     */
    boolean logTime() default true;
}
