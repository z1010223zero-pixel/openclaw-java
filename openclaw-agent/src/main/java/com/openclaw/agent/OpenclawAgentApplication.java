package com.openclaw.agent;

import com.openclaw.agent.provider.AIProvider;
import com.openclaw.agent.provider.AIProviderFactory;
import com.openclaw.agent.provider.OpenAIProvider;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

/**
 * OpenClaw Agent Service Application
 * Handles AI agent orchestration and execution
 */
@SpringBootApplication(scanBasePackages = "com.openclaw")
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.openclaw.common.feign")
@MapperScan("com.openclaw.agent.mapper")
public class OpenclawAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenclawAgentApplication.class, args);
    }

    /**
     * Register AI providers
     */
    @Bean
    public AIProviderFactory aiProviderFactory(OpenAIProvider openAIProvider) {
        AIProviderFactory factory = new AIProviderFactory();
        factory.registerProvider(openAIProvider);
        return factory;
    }
}