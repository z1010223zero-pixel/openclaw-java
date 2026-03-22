package com.openclaw.router;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Router Service Application
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.openclaw.router.mapper")
public class OpenclawRouterApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenclawRouterApplication.class, args);
    }
}
