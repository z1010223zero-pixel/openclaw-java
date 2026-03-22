package com.openclaw.skill;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Skill Service Application
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.openclaw.skill.mapper")
public class OpenclawSkillApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenclawSkillApplication.class, args);
    }
}
