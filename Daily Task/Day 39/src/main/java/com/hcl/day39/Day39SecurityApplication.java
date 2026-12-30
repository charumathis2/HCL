package com.hcl.day39;

import com.hcl.day39.security.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(JwtProperties.class)
public class Day39SecurityApplication {

    public static void main(String[] args) {
        SpringApplication.run(Day39SecurityApplication.class, args);
    }
}
