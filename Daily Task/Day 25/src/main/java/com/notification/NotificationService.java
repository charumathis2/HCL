package com.notification;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationSender emailSender;
    private final NotificationSender smsSender;

    public NotificationService(
            NotificationSender emailSender,
            @Qualifier("sms") NotificationSender smsSender) {
        this.emailSender = emailSender;
        this.smsSender = smsSender;
    }

    public void sendNotifications() {
        emailSender.sendNotification("Welcome!");
        smsSender.sendNotification("Your OTP is 1234");
    }
}