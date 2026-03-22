package com.openclaw.session;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * OpenClaw Session Service Application
 * Handles session management and state
 */
@SpringBootApplication(scanBasePackages = "com.openclaw")
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.openclaw.common.feign")
@MapperScan("com.openclaw.session.mapper")
@EnableScheduling
public class OpenclawSessionApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenclawSessionApplication.class, args);
    }
}
