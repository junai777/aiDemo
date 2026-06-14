package com.example.aidemo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class AiConfig {

    @Bean
    public RestClient.Builder deepSeekRestClientBuilder() {
        // 使用 SimpleClientHttpRequestFactory 设置超时
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(10)); // 10秒连接超时
        factory.setReadTimeout(Duration.ofSeconds(120));  // 120秒读取超时

        return RestClient.builder().requestFactory(factory);
    }
}