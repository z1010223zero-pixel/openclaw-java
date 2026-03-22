package com.openclaw.channel;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * OpenClaw Channel Service Application
 * Handles multi-channel message integration
 */
@SpringBootApplication(scanBasePackages = "com.openclaw")
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.openclaw.common.feign")
@MapperScan("com.openclaw.channel.mapper")
public class OpenclawChannelApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenclawChannelApplication.class, args);
    }
}
