package com.notification;

import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Scope;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Component
@Scope("singleton")
public class SingletonBean {

    public SingletonBean() {
        System.out.println("SingletonBean constructor called");
    }

    @PostConstruct
    public void init() {
        System.out.println("SingletonBean initialized");
    }

    @PreDestroy
    public void destroy() {
        System.out.println("SingletonBean destroyed");
    }
}