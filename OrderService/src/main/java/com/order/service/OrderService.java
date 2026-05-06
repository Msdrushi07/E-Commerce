package com.order.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.order.entity.Cart;
import com.order.entity.CartItem;
import com.order.entity.Order;
import com.order.entity.OrderCreatedEvent;
import com.order.entity.OrderItem;
import com.order.entity.PaymentRequest;
import com.order.entity.ProductResponse;
import com.order.event.OrderEventProducer;
import com.order.repository.OrderRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final ProductClient productClient;
    private final CartClient cartClient;
    private final PaymentClient paymentClient;
    private final NotificationClient notificationClient;
    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;

    public Order createOrder(String userId) {
    	
    	if (orderRepository.existsByUserIdAndStatus(userId,"CREATED")) {
    	    throw new RuntimeException("Order already in progress");
    	}

        // 1. Get cart
        Cart cart = cartClient.getCart(userId);

        if (cart == null || cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        // 2. Validate + Reduce Stock (IMPORTANT)
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem item : cart.getItems()) {

            ProductResponse product = productClient.getProductById(item.getProductId());

            // 🔥 Atomic stock update
            boolean stockUpdated = productClient.reduceStock(item.getProductId(), item.getQuantity());

            if (!stockUpdated) {
                throw new RuntimeException("Insufficient stock for product: " + item.getProductId());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPrice(product.getPrice()); // snapshot

            orderItems.add(orderItem);
        }

        // 3. Calculate total
        double total = orderItems.stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();

        // 4. Save order (CREATED)
        Order order = new Order();
        order.setUserId(userId);
        order.setTotalAmount(total);
        order.setStatus("CREATED");
        order.setCreatedAt(LocalDateTime.now());
        order.setItems(orderItems);

        orderItems.forEach(i -> i.setOrder(order));

        Order savedOrder = orderRepository.save(order);
        
        OrderCreatedEvent oce = new OrderCreatedEvent(String.valueOf(order.getId()), userId, total);
        
        orderEventProducer.publishOrderCreatedEvent(oce);
        	

//        // 5. Process payment
//        PaymentResponse paymentResponse =
//                paymentClient.processPayment(new PaymentRequest(
//                        savedOrder.getId(),
//                        userId,
//                        total
//                ));
//
//        // 6. Update order based on payment
//        if ("SUCCESS".equals(paymentResponse.getStatus())) {
//
//            savedOrder.setStatus("CONFIRMED");
//            orderRepository.save(savedOrder);
//
//            // 7. Clear cart ONLY after success
//            cartClient.clearCart(userId);
//
//            // 8. Send notification (non-critical)
//            try {
//                notificationClient.sendNotification(
//                        new NotificationRequest(userId, "Order placed successfully")
//                );
//            } catch (Exception e) {
//                // just log
//            }
//
//        } else {
//            savedOrder.setStatus("FAILED");
//            orderRepository.save(savedOrder);
//        }

        return savedOrder;
    }
}