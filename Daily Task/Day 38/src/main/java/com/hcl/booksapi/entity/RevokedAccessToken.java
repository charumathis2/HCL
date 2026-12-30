package com.hcl.booksapi.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
    name = "revoked_access_tokens",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_revoked_access_tokens_jti", columnNames = "jti")
    }
)
public class RevokedAccessToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String jti;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked_at", nullable = false)
    private Instant revokedAt;

    public RevokedAccessToken() {}

    public RevokedAccessToken(String jti, Instant expiresAt, Instant revokedAt) {
        this.jti = jti;
        this.expiresAt = expiresAt;
        this.revokedAt = revokedAt;
    }

    public Long getId() { return id; }
    public String getJti() { return jti; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getRevokedAt() { return revokedAt; }
}
