package com.order.service;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationClient {

    private final WebClient webClient;

    @Retry(name = "notificationRetry")
    @CircuitBreaker(name = "notificationCB", fallbackMethod = "notificationFallback")
    public void sendNotification(NotificationRequest request) {

        webClient.post()
                .uri("/notifications")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    public void notificationFallback(NotificationRequest request, Throwable ex) {
        // Just log, don't fail
        System.out.println("Notification failed: " + ex.getMessage());
    }
}