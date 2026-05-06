package com.order.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.order.entity.Order;
import com.order.event.PaymentProcessedEvent;
import com.order.repository.OrderRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentResultConsumer {

    private final OrderRepository orderRepository;

    @KafkaListener(topics = "payment-events", groupId = "order-group")
    public void handlePaymentResult(PaymentProcessedEvent event) {

        Order order = orderRepository.findById(Integer.parseInt(event.getOrderId()))
                .orElseThrow();

        if ("SUCCESS".equals(event.getStatus())) {
            order.setStatus("CONFIRMED");
        } else {
            order.setStatus("FAILED");
        }

        orderRepository.save(order);
    }
}