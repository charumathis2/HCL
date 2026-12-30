package com.hcl.booksapi.service;

import com.hcl.booksapi.dto.AuthResponse;
import com.hcl.booksapi.dto.LoginRequest;
import com.hcl.booksapi.dto.RefreshTokenRequest;
import com.hcl.booksapi.entity.AppUser;
import com.hcl.booksapi.entity.RefreshToken;
import com.hcl.booksapi.entity.RevokedAccessToken;
import com.hcl.booksapi.repository.AppUserRepository;
import com.hcl.booksapi.repository.RefreshTokenRepository;
import com.hcl.booksapi.repository.RevokedAccessTokenRepository;
import com.hcl.booksapi.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Transactional
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AppUserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RevokedAccessTokenRepository revokedAccessTokenRepository;
    private final UserDetailsService userDetailsService;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            AppUserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            RevokedAccessTokenRepository revokedAccessTokenRepository,
            UserDetailsService userDetailsService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.revokedAccessTokenRepository = revokedAccessTokenRepository;
        this.userDetailsService = userDetailsService;
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        AppUser appUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        return issueTokenPair(userDetails, appUser);
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        String rawRefreshToken = request.refreshToken();
        Claims claims;
        try {
            claims = jwtService.parseAndValidate(rawRefreshToken, JwtService.TYPE_REFRESH);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BadCredentialsException("Invalid or expired refresh token");
        }

        RefreshToken stored = refreshTokenRepository.findByToken(rawRefreshToken)
                .orElseThrow(() -> new BadCredentialsException("Refresh token not recognized"));

        if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) {
            throw new BadCredentialsException("Refresh token has been revoked or expired");
        }

        // Rotate refresh token: revoke old token and issue a fresh pair
        stored.setRevoked(true);
        refreshTokenRepository.save(stored);

        String username = claims.getSubject();
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        if (!userDetails.isEnabled()) {
            throw new BadCredentialsException("User account is disabled");
        }

        AppUser appUser = stored.getUser();
        return issueTokenPair(userDetails, appUser);
    }

    public void logout(String bearerHeader, String rawRefreshToken) {
        Instant now = Instant.now();

        if (bearerHeader != null && bearerHeader.startsWith("Bearer ")) {
            String accessToken = bearerHeader.substring("Bearer ".length()).trim();
            try {
                Claims claims = jwtService.parseAndValidate(accessToken, JwtService.TYPE_ACCESS);
                String jti = claims.getId();
                if (jti != null && !revokedAccessTokenRepository.existsByJti(jti)) {
                    revokedAccessTokenRepository.save(
                            new RevokedAccessToken(jti, claims.getExpiration().toInstant(), now));
                }
            } catch (JwtException | IllegalArgumentException ignored) {
                // Token already invalid or expired; proceed to revoke refresh token if supplied.
            }
        }

        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            refreshTokenRepository.findByToken(rawRefreshToken).ifPresent(token -> {
                token.setRevoked(true);
                refreshTokenRepository.save(token);
            });
        }
    }

    private AuthResponse issueTokenPair(UserDetails userDetails, AppUser appUser) {
        Instant now = Instant.now();
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        RefreshToken entity = new RefreshToken(
                refreshToken,
                appUser,
                now.plusMillis(jwtService.getRefreshTokenExpirationMs()),
                now);
        refreshTokenRepository.save(entity);

        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                jwtService.getAccessTokenExpirationSeconds());
    }
}
