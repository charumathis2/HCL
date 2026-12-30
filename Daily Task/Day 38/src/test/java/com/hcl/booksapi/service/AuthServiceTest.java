package com.hcl.booksapi.service;

import com.hcl.booksapi.dto.AuthResponse;
import com.hcl.booksapi.dto.LoginRequest;
import com.hcl.booksapi.dto.RefreshTokenRequest;
import com.hcl.booksapi.entity.AppUser;
import com.hcl.booksapi.entity.RefreshToken;
import com.hcl.booksapi.entity.RevokedAccessToken;
import com.hcl.booksapi.entity.Role;
import com.hcl.booksapi.repository.AppUserRepository;
import com.hcl.booksapi.repository.RefreshTokenRepository;
import com.hcl.booksapi.repository.RevokedAccessTokenRepository;
import com.hcl.booksapi.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String TEST_SECRET =
            Base64.getEncoder().encodeToString("fedcba9876543210fedcba9876543210".getBytes());

    @Mock private AuthenticationManager authenticationManager;
    @Mock private AppUserRepository userRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private RevokedAccessTokenRepository revokedAccessTokenRepository;
    @Mock private UserDetailsService userDetailsService;

    private JwtService jwtService;
    private AuthService authService;
    private AppUser appUser;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(TEST_SECRET, 300_000L, 604_800_000L);
        authService = new AuthService(
                authenticationManager,
                jwtService,
                userRepository,
                refreshTokenRepository,
                revokedAccessTokenRepository,
                userDetailsService);
        appUser = new AppUser("alice", "encoded", true, Set.of(new Role("ROLE_USER")));
        userDetails = User.builder()
                .username("alice")
                .password("encoded")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_USER")))
                .build();
    }

    @Test
    void loginIssuesFiveMinuteAccessAndPersistedRefreshToken() {
        when(authenticationManager.authenticate(any()))
                .thenReturn(new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()));
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(appUser));

        AuthResponse response = authService.login(new LoginRequest("alice", "pass"));

        assertEquals("Bearer", response.tokenType());
        assertEquals(300L, response.expiresInSeconds());
        assertNotNull(response.accessToken());
        assertNotNull(response.refreshToken());
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    void refreshRotatesTokensAndRevokesPreviousRefreshToken() {
        String oldRefresh = jwtService.generateRefreshToken(userDetails);
        RefreshToken stored = new RefreshToken(oldRefresh, appUser, Instant.now().plusSeconds(3600), Instant.now());

        when(refreshTokenRepository.findByToken(oldRefresh)).thenReturn(Optional.of(stored));
        when(userDetailsService.loadUserByUsername("alice")).thenReturn(userDetails);

        AuthResponse rotated = authService.refresh(new RefreshTokenRequest(oldRefresh));

        assertTrue(stored.isRevoked());
        assertNotEquals(oldRefresh, rotated.refreshToken());
        verify(refreshTokenRepository, times(2)).save(any(RefreshToken.class));
    }

    @Test
    void refreshRejectsRevokedToken() {
        String oldRefresh = jwtService.generateRefreshToken(userDetails);
        RefreshToken revoked = new RefreshToken(oldRefresh, appUser, Instant.now().plusSeconds(3600), Instant.now());
        revoked.setRevoked(true);
        when(refreshTokenRepository.findByToken(oldRefresh)).thenReturn(Optional.of(revoked));

        assertThrows(BadCredentialsException.class,
                () -> authService.refresh(new RefreshTokenRequest(oldRefresh)));
    }

    @Test
    void logoutRevokesAccessJtiAndRefreshToken() {
        String access = jwtService.generateAccessToken(userDetails);
        String refresh = jwtService.generateRefreshToken(userDetails);
        RefreshToken stored = new RefreshToken(refresh, appUser, Instant.now().plusSeconds(3600), Instant.now());

        when(revokedAccessTokenRepository.existsByJti(any())).thenReturn(false);
        when(refreshTokenRepository.findByToken(refresh)).thenReturn(Optional.of(stored));

        authService.logout("Bearer " + access, refresh);

        assertTrue(stored.isRevoked());
        verify(revokedAccessTokenRepository).save(any(RevokedAccessToken.class));
        verify(refreshTokenRepository).save(stored);
    }
}
