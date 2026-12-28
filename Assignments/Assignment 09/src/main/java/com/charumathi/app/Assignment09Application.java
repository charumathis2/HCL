
package com.charumathi.app;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Assignment09Application {

    private static final Logger logger =
            LoggerFactory.getLogger(Assignment09Application.class);

    public static void main(String[] args) {

        SpringApplication.run(Assignment09Application.class, args);

        logger.info("Assignment 09 application started successfully");
    }
}
