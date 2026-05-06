package com.cart.service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Optional;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.cart.model.Cart;
import com.cart.model.CartItem;
import com.cart.model.ProductResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartService {

    private final RedisTemplate<String, Object> redisTemplate;

    private final ProductClient productClient;
    private static final String PREFIX = "cart:";

    public Cart getCart(String userId) {
        return (Cart) redisTemplate.opsForValue().get(PREFIX + userId);
    }

    public Cart addToCart(String userId, CartItem requestItem) {

        // 🔥 Step 1: Validate product via Product Service
        ProductResponse product = productClient.getProductById(requestItem.getProductId());

        if (product == null) {
            throw new RuntimeException("Product not found");
        }

        if (product.getStock() <= 0) {
            throw new RuntimeException("Product out of stock");
        }

        // 🔥 Step 2: Get existing cart
        Cart cart = (Cart) redisTemplate.opsForValue().get(PREFIX + userId);

        if (cart == null) {
            cart = new Cart();
            cart.setUserId(userId);
            cart.setItems(new ArrayList<>());
        }

        // 🔥 Step 3: Check if product already exists
        Optional<CartItem> existing = cart.getItems()
                .stream()
                .filter(i -> i.getProductId().equals(product.getId()))
                .findFirst();

        if (existing.isPresent()) {
            existing.get().setQuantity(
                    existing.get().getQuantity() + requestItem.getQuantity()
            );
        } else {
            CartItem item = new CartItem();
            item.setProductId(product.getId());
            item.setName(product.getName());      // trusted data
            item.setPrice(product.getPrice());    // trusted data
            item.setQuantity(requestItem.getQuantity());

            cart.getItems().add(item);
        }

        // 🔥 Step 4: Recalculate total
        double total = cart.getItems().stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();

        cart.setTotalPrice(total);

        // 🔥 Step 5: Save to Redis
        redisTemplate.opsForValue()
                .set(PREFIX + userId, cart, Duration.ofHours(2));

        return cart;
    }
}