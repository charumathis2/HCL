package com.notification;

import org.springframework.stereotype.Component;

@Component("sms")
public class SmsNotification implements NotificationSender {

    @Override
    public void sendNotification(String message) {
        System.out.println("SMS: " + message);
    }
}