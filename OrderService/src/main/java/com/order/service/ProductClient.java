package com.order.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.order.entity.ProductResponse;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ProductClient {

    private final WebClient productWebClient;

    public ProductResponse getProductById(String productId) {

        return productWebClient.get()
                .uri("/products/{id}", productId)
                .retrieve()
                .onStatus(status -> status.is4xxClientError(),
                        response -> Mono.error(new RuntimeException("Product not found")))
                .onStatus(status -> status.is5xxServerError(),
                        response -> Mono.error(new RuntimeException("Product service unavailable")))
                .bodyToMono(ProductResponse.class)
                .block(); // blocking for now
    }

	public boolean reduceStock(String productId, int quantity) {
		// TODO Auto-generated method stub
		return false;
	}
}
