package com.payment.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.payment.event.OrderCreatedEvent;
import com.payment.event.PaymentProcessedEvent;
import com.payment.event.OrderCreatedEvent;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentConsumer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = "order-events", groupId = "payment-group")
    public void handleOrderCreated(OrderCreatedEvent event) {

        System.out.println("Processing payment for order: " + event.getOrderId());

        // Simulate payment
        String status = processPayment(event);

        // 🔥 Publish result
        kafkaTemplate.send("payment-events",
                new PaymentProcessedEvent(event.getOrderId(), status));
    }

    private String processPayment(OrderCreatedEvent event) {
        return "SUCCESS"; // or FAILED
    }
}