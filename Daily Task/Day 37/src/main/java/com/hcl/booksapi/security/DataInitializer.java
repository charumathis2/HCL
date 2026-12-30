package com.hcl.booksapi.security;

import com.hcl.booksapi.entity.AppUser;
import com.hcl.booksapi.entity.Role;
import com.hcl.booksapi.repository.AppUserRepository;
import com.hcl.booksapi.repository.RoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final AppUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    private final String userUsername;
    private final String userPassword;
    private final String adminUsername;
    private final String adminPassword;

    public DataInitializer(
            AppUserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.security.seed.user-username:user}") String userUsername,
            @Value("${app.security.seed.user-password:}") String userPassword,
            @Value("${app.security.seed.admin-username:admin}") String adminUsername,
            @Value("${app.security.seed.admin-password:}") String adminPassword) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.userUsername = userUsername;
        this.userPassword = userPassword;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_USER")));
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN")));

        seedUserIfConfigured(userUsername, userPassword, Set.of(userRole));
        seedUserIfConfigured(adminUsername, adminPassword, Set.of(adminRole, userRole));
    }

    private void seedUserIfConfigured(String username, String rawPassword, Set<Role> roles) {
        if (rawPassword == null || rawPassword.isBlank()) {
            log.info("Skipping seed for user '{}' because no password env var is configured.", username);
            return;
        }
        if (userRepository.existsByUsername(username)) {
            return;
        }
        AppUser appUser = new AppUser(username, passwordEncoder.encode(rawPassword), true, roles);
        userRepository.save(appUser);
        log.info("Seeded DB user '{}' with BCrypt-encoded password and {} role(s).", username, roles.size());
    }
}
