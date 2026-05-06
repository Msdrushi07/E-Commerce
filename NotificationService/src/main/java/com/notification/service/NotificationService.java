package com.notification.service;

import org.springframework.stereotype.Service;

import com.notification.entity.NotificationRequest;

@Service
public class NotificationService {

    public void sendNotification(NotificationRequest request) {

        // Simulate sending notification
        System.out.println("=================================");
        System.out.println("Notification Sent");
        System.out.println("User: " + request.getUserId());
        System.out.println("Message: " + request.getMessage());
        System.out.println("=================================");
    }
}