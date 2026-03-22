package com.openclaw.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Config Service Application
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.openclaw.config.mapper")
public class OpenclawConfigApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenclawConfigApplication.class, args);
    }
}
