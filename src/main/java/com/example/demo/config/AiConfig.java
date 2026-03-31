package com.example.demo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * AI配置类
 * 
 * @author demo
 * @since 1.0.0
 */
@Configuration
public class AiConfig {

    @Value("${ai.deepseek.api-key:sk-9d2063fdb3a640e9ad57e9b9de7ee6e8}")
    private String deepSeekApiKey;

    @Value("${ai.deepseek.base-url:https://api.deepseek.com}")
    private String deepSeekBaseUrl;

    @Value("${ai.deepseek.model:deepseek-chat}")
    private String deepSeekModel;

    /**
     * 配置WebClient用于HTTP请求
     */
    @Bean
    public WebClient webClient() {
        // 使用默认的HttpClient，不设置任何超时
        return WebClient.builder()
            .baseUrl(deepSeekBaseUrl)
            .defaultHeader("Authorization", "Bearer " + deepSeekApiKey)
            .defaultHeader("Content-Type", "application/json")
            .build();
    }

    /**
     * 获取DeepSeek API Key
     */
    public String getDeepSeekApiKey() {
        return deepSeekApiKey;
    }

    /**
     * 获取DeepSeek Base URL
     */
    public String getDeepSeekBaseUrl() {
        return deepSeekBaseUrl;
    }

    /**
     * 获取DeepSeek Model
     */
    public String getDeepSeekModel() {
        return deepSeekModel;
    }
}
