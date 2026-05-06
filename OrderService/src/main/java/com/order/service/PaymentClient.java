package com.order.service;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.order.entity.PaymentRequest;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class PaymentClient {

    private final WebClient webClient;

    @Retry(name = "paymentRetry")
    @CircuitBreaker(name = "paymentCB", fallbackMethod = "paymentFallback")
    public PaymentResponse processPayment(PaymentRequest request) {

        return webClient.post()
                .uri("/payments")
                .bodyValue(request)
                .retrieve()
                .onStatus(status -> status.is5xxServerError(),
                        response -> Mono.error(new RuntimeException("Payment error")))
                .bodyToMono(PaymentResponse.class)
                .block();
    }

    public PaymentResponse paymentFallback(PaymentRequest request, Throwable ex) {
        return new PaymentResponse("FAILED");
    }
}