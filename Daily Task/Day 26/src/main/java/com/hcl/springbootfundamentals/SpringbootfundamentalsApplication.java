package com.hcl.springbootfundamentals;

import com.hcl.springbootfundamentals.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class SpringbootfundamentalsApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringbootfundamentalsApplication.class, args);
    }
}