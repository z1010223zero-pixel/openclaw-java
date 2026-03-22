package com.openclaw.tool;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Tool Service Application
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.openclaw.tool.mapper")
public class OpenclawToolApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenclawToolApplication.class, args);
    }
}
