package com.hcl.securityjwt.config;

import com.hcl.securityjwt.entity.AppUser;
import com.hcl.securityjwt.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initializeAdmin(
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            if (!userRepository.existsByUsername("admin")) {

                AppUser admin = new AppUser(
                        "admin",
                        passwordEncoder.encode("Admin@12345"),
                        "ADMIN"
                );

                userRepository.save(admin);
                System.out.println("Test admin account created!");
            }
        };
    }
}