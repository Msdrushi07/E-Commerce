package com.payment.entity;

import lombok.Data;

@Data
public class PaymentRequest {
    private Long orderId;
    private String userId;
    private double amount;
}
