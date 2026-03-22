package com.openclaw.plugin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Plugin Service Application
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.openclaw.plugin.mapper")
public class OpenclawPluginApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenclawPluginApplication.class, args);
    }
}
