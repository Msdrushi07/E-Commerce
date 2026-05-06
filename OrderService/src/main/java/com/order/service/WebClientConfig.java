package com.order.service;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.order.entity.ProductResponse;

import lombok.RequiredArgsConstructor;



@Configuration
public class WebClientConfig {

    @Bean("productWebClient")
    public WebClient productWebClient() {
        return WebClient.builder()
                .baseUrl("http://localhost:8082") // Product Service
                .build();
    }

    @Bean("cartWebClient")
    public WebClient cartWebClient() {
        return WebClient.builder()
                .baseUrl("http://localhost:8083") // Cart Service
                .build();
    }
}
