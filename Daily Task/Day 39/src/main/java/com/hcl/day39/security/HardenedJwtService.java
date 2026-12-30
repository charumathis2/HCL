package com.hcl.day39.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Remediated JWT service fixing Config 2 flaws:
 * - F2-1: Secret is externalized via JwtProperties (no hard-coded secret).
 * - F2-2: Fails fast if decoded key is shorter than 32 bytes (256 bits).
 * - F2-3: Always sets iat, exp (5m access / 24h refresh), jti, iss, and type.
 * - F2-4: Never logs raw JWTs, headers, or signing keys.
 * - F2-5: Verifies signature, algorithm, issuer, expiration, and token type strictly.
 * - F2-6: Enforces jti revocation list and throws explicit InvalidTokenException.
 */
@Service
public class HardenedJwtService {

    public static final String CLAIM_TYPE = "type";
    public static final String CLAIM_ROLES = "roles";
    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";
    private static final int MIN_HS256_KEY_BYTES = 32;

    private static final Logger log = LoggerFactory.getLogger(HardenedJwtService.class);

    private final JwtProperties properties;
    private final SecretKey signingKey;
    private final TokenRevocationService revocationService;

    public HardenedJwtService(JwtProperties properties, TokenRevocationService revocationService) {
        this.properties = properties;
        this.revocationService = revocationService;
        this.signingKey = buildValidatedKey(properties.secret());
    }

    static SecretKey buildValidatedKey(String base64Secret) {
        if (base64Secret == null || base64Secret.isBlank()) {
            throw new IllegalStateException("JWT_SECRET must be configured with a Base64-encoded 256-bit+ key");
        }
        byte[] keyBytes = Decoders.BASE64.decode(base64Secret);
        if (keyBytes.length < MIN_HS256_KEY_BYTES) {
            throw new IllegalStateException(
                    "Weak JWT signing key: expected at least " + MIN_HS256_KEY_BYTES
                            + " bytes (256 bits), got " + keyBytes.length + " bytes"
            );
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateAccessToken(String username, List<String> roles) {
        return generateToken(username, roles, TYPE_ACCESS, properties.accessTokenExpiration());
    }

    public String generateRefreshToken(String username, List<String> roles) {
        return generateToken(username, roles, TYPE_REFRESH, properties.refreshTokenExpiration());
    }

    public Claims validateAccessToken(String token) {
        return validateToken(token, TYPE_ACCESS);
    }

    public Claims validateRefreshToken(String token) {
        return validateToken(token, TYPE_REFRESH);
    }

    private String generateToken(String username, List<String> roles, String type, Duration ttl) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(ttl);
        String jti = UUID.randomUUID().toString();

        String token = Jwts.builder()
                .id(jti)
                .issuer(properties.issuer())
                .subject(username)
                .claim(CLAIM_TYPE, type)
                .claim(CLAIM_ROLES, roles)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();

        // Log ONLY non-sensitive metadata — NEVER the raw token or signing key!
        log.debug("Issued {} token jti={} for subject={} expiresAt={}", type, jti, username, expiresAt);
        return token;
    }

    private Claims validateToken(String token, String expectedType) {
        if (token == null || token.isBlank()) {
            throw new InvalidTokenException("Token is missing");
        }

        Claims claims;
        try {
            claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .requireIssuer(properties.issuer())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException ex) {
            throw new InvalidTokenException("Token has expired", ex);
        } catch (SignatureException ex) {
            throw new InvalidTokenException("Invalid token signature", ex);
        } catch (MalformedJwtException ex) {
            throw new InvalidTokenException("Malformed JWT token", ex);
        } catch (UnsupportedJwtException ex) {
            throw new InvalidTokenException("Unsupported JWT algorithm or format", ex);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new InvalidTokenException("Invalid JWT token", ex);
        }

        String actualType = claims.get(CLAIM_TYPE, String.class);
        if (!expectedType.equals(actualType)) {
            throw new InvalidTokenException("Invalid token type: expected '" + expectedType + "'");
        }

        String jti = claims.getId();
        if (jti == null || jti.isBlank()) {
            throw new InvalidTokenException("Missing required 'jti' claim");
        }
        if (revocationService.isRevoked(jti)) {
            throw new InvalidTokenException("Token has been revoked");
        }

        return claims;
    }

    @SuppressWarnings("unchecked")
    public List<String> extractRoles(Claims claims) {
        Object roles = claims.get(CLAIM_ROLES);
        if (roles instanceof List<?> list) {
            return list.stream().map(String::valueOf).toList();
        }
        return List.of();
    }
}
