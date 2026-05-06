package com.notification.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.notification.events.PaymentProcessedEvent;

@Service
public class NotificationConsumer {

    @KafkaListener(topics = "payment-events", groupId = "notification-group")
    public void sendNotification(PaymentProcessedEvent event) {

        if ("SUCCESS".equals(event.getStatus())) {
            System.out.println("Sending success notification for order " + event.getOrderId());
        } else {
            System.out.println("Sending failure notification");
        }
    }
}
