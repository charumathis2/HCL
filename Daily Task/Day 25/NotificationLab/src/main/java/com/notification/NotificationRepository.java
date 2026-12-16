package com.notification;

import org.springframework.stereotype.Repository;

@Repository
public class NotificationRepository {

    public void save(String message) {
        System.out.println("Saving notification: " + message);
    }
}