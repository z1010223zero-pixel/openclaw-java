package com.openclaw.memory;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Memory Service Application
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.openclaw.memory.mapper")
public class OpenclawMemoryApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenclawMemoryApplication.class, args);
    }
}
