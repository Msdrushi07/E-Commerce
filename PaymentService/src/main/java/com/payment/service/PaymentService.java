package com.payment.service;

import java.time.LocalDateTime;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.payment.entity.Payment;
import com.payment.entity.PaymentRequest;
import com.payment.entity.PaymentResponse;
import com.payment.event.PaymentProcessedEvent;
import com.payment.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public PaymentResponse processPayment(PaymentRequest request) {

        // 🧠 Simulate payment gateway
        boolean success = Math.random() > 0.2; // 80% success

        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setUserId(request.getUserId());
        payment.setAmount(request.getAmount());
        payment.setCreatedAt(LocalDateTime.now());

        if (success) {
            payment.setStatus("SUCCESS");
        } else {
            payment.setStatus("FAILED");
        }

        paymentRepository.save(payment);
     // 🔥 Publish result
        kafkaTemplate.send("payment-events",
                new PaymentProcessedEvent(String.valueOf(request.getOrderId()), payment.getStatus()));
        

        return new PaymentResponse(payment.getStatus());
    }

    public Payment getByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }
}