package com.hcl.booksapi.security;

import com.hcl.booksapi.entity.AppUser;
import com.hcl.booksapi.entity.Role;
import com.hcl.booksapi.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private AppUserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @Test
    void loadsUserWithRolesAndEncodedPassword() {
        String encoded = new BCryptPasswordEncoder().encode("s3cr3t!");
        AppUser appUser = new AppUser(
                "alice",
                encoded,
                true,
                Set.of(new Role("ROLE_USER"), new Role("ROLE_ADMIN")));
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(appUser));

        UserDetails details = userDetailsService.loadUserByUsername("alice");

        assertEquals("alice", details.getUsername());
        assertEquals(encoded, details.getPassword());
        assertTrue(details.isEnabled());
        assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
        assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void mapsDisabledUserFlag() {
        AppUser disabled = new AppUser("bob", "hash", false, Set.of(new Role("ROLE_USER")));
        when(userRepository.findByUsername("bob")).thenReturn(Optional.of(disabled));

        UserDetails details = userDetailsService.loadUserByUsername("bob");

        assertFalse(details.isEnabled());
    }

    @Test
    void throwsWhenUserNotFound() {
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("unknown"));
    }

    @Test
    void bcryptEncoderProducesSaltedVerifiableHash() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash1 = encoder.encode("demo-pass");
        String hash2 = encoder.encode("demo-pass");

        assertNotEquals(hash1, hash2);
        assertTrue(encoder.matches("demo-pass", hash1));
        assertFalse(encoder.matches("wrong-pass", hash1));
    }
}
