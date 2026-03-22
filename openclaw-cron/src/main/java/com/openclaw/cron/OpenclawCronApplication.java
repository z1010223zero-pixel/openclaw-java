package com.openclaw.cron;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Cron Service Application
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.openclaw.cron.mapper")
public class OpenclawCronApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenclawCronApplication.class, args);
    }
}
