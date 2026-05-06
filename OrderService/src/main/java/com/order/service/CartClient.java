package com.order.service;

import org.springframework.beans.factory.annotation.Qualifier;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.order.entity.Cart;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class CartClient {

    private final WebClient cartWebClient;

    @Retry(name = "cartRetry")
    @CircuitBreaker(name = "cartCB")
    public Cart getCart(String userId) {

        return cartWebClient.get()
                .uri("/cart/" + userId)
                .retrieve()
                .bodyToMono(Cart.class)
                .block();
    }

    @Retry(name = "cartRetry")
    @CircuitBreaker(name = "cartCB")
    public void clearCart(String userId) {

    	cartWebClient.delete()
                .uri("/cart/" + userId)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }
}