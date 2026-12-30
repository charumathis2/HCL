/*
 * ============================================================================
 * VULNERABLE SAMPLE #1 — DO NOT DEPLOY OR PLACE ON ACTIVE CLASSPATH
 * Simulated AI-generated Spring Security config for Day 39 Flaw Hunt.
 * Remediated version: src/main/java/com/hcl/day39/config/HardenedSecurityConfig.java
 * ============================================================================
 */
package samples.vulnerable;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class Config1_AiWebSecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // FLAW F1-2: CSRF disabled globally even though formLogin() creates stateful cookies!
            .csrf(csrf -> csrf.disable())
            // FLAW F1-5: Overly permissive CORS paired with allowCredentials(true)
            .cors(Customizer.withDefaults())
            // FLAW F1-6: Clickjacking and MIME-sniffing protections disabled
            .headers(headers -> headers
                .frameOptions(frame -> frame.disable())
                .contentTypeOptions(content -> content.disable())
            )
            // FLAW F1-1: permitAll() is far too broad — exposes /api/**, /admin/**, /actuator/** and defaults to open!
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/**", "/admin/**", "/actuator/**").permitAll()
                .anyRequest().permitAll()
            )
            .formLogin(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("*"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    @SuppressWarnings("deprecation")
    public PasswordEncoder passwordEncoder() {
        // FLAW F1-3: Plaintext password encoder (NoOpPasswordEncoder)
        return NoOpPasswordEncoder.getInstance();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        // FLAW F1-4: Hard-coded privileged credentials in source code
        UserDetails admin = User.withUsername("admin")
                .password("Admin@12345")
                .roles("ADMIN")
                .build();
        return new InMemoryUserDetailsManager(admin);
    }
}
