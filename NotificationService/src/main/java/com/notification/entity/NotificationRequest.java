package com.notification.entity;

import lombok.Data;

@Data
public class NotificationRequest {

    private String userId;
    private String message;
}