package com.hcl.springbootfundamentals.service;

import org.springframework.stereotype.Service;

@Service
public class WelcomeService {

    public String getWelcomeMessage() {
        return "Welcome to Spring Boot Fundamentals!";
    }
}