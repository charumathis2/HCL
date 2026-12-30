package com.hcl.booksapi.repository;

import com.hcl.booksapi.entity.RevokedAccessToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RevokedAccessTokenRepository extends JpaRepository<RevokedAccessToken, Long> {
    boolean existsByJti(String jti);
}
