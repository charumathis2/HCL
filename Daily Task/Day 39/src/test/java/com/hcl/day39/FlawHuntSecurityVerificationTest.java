package com.hcl.day39;

import com.hcl.day39.security.HardenedJwtService;
import com.hcl.day39.security.InvalidTokenException;
import com.hcl.day39.security.JwtProperties;
import com.hcl.day39.security.TokenRevocationService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class FlawHuntSecurityVerificationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HardenedJwtService jwtService;

    @Autowired
    private TokenRevocationService revocationService;

    @Autowired
    private JwtProperties jwtProperties;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtProperties.secret()));
    }

    @Nested
    @DisplayName("Config 1 Fixes — Web Security, CSRF, CORS, Headers, PasswordEncoder")
    class Config1Tests {

        @Test
        @DisplayName("F1-1: Protected endpoints require authentication (no broad permitAll)")
        void apiEndpointsRejectUnauthenticated() throws Exception {
            mockMvc.perform(get("/api/orders/1"))
                    .andExpect(status().isUnauthorized());
            mockMvc.perform(get("/api/orders"))
                    .andExpect(status().isUnauthorized());
            mockMvc.perform(get("/admin/dashboard"))
                    .andExpect(status().is3xxRedirection());
        }

        @Test
        @DisplayName("F1-2: Cookie/session web route enforces CSRF token")
        void webRouteEnforcesCsrf() throws Exception {
            mockMvc.perform(post("/web/action").with(user("alice").roles("USER")))
                    .andExpect(status().isForbidden());

            mockMvc.perform(post("/web/action").with(user("alice").roles("USER")).with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("accepted"));
        }

        @Test
        @DisplayName("F1-3: PasswordEncoder uses BCrypt (never plaintext NoOp)")
        void usesBcryptPasswordEncoder() {
            String hashed = passwordEncoder.encode("SecretPass!123");
            assertThat(hashed).isNotEqualTo("SecretPass!123");
            assertThat(hashed).startsWith("$2");
            assertThat(passwordEncoder.matches("SecretPass!123", hashed)).isTrue();
        }

        @Test
        @DisplayName("F1-5: CORS allows only explicitly allowlisted origin and rejects evil origin")
        void corsRejectsUnknownOrigin() throws Exception {
            mockMvc.perform(options("/api/orders/my")
                            .header(HttpHeaders.ORIGIN, "https://app.example.com")
                            .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                    .andExpect(status().isOk())
                    .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "https://app.example.com"));

            mockMvc.perform(options("/api/orders/my")
                            .header(HttpHeaders.ORIGIN, "https://evil.attacker.com")
                            .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("F1-6: Security headers DENY framing, nosniff, and CSP are present")
        void securityHeadersPresent() throws Exception {
            String token = jwtService.generateAccessToken("alice", List.of("ROLE_USER"));
            mockMvc.perform(get("/api/orders/my")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(header().string("X-Frame-Options", "DENY"))
                    .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                    .andExpect(header().string("Content-Security-Policy", "default-src 'self'"));
        }
    }

    @Nested
    @DisplayName("Config 2 Fixes — JWT Secret Strength, Expiry, Signature, Revocation, Logging")
    class Config2Tests {

        @Test
        @DisplayName("F2-1 & F2-2: Rejects blank or weak (<256-bit) JWT secrets fail-fast")
        void rejectsBlankOrWeakSecret() {
            String weakBase64 = Base64.getEncoder().encodeToString("secret12345".getBytes(StandardCharsets.UTF_8));
            assertThatThrownBy(() -> new HardenedJwtService(
                    new JwtProperties("", "iss", Duration.ofMinutes(5), Duration.ofDays(1)),
                    revocationService
            )).isInstanceOf(IllegalStateException.class);

            assertThatThrownBy(() -> new HardenedJwtService(
                    new JwtProperties(weakBase64, "iss", Duration.ofMinutes(5), Duration.ofDays(1)),
                    revocationService
            )).isInstanceOf(IllegalStateException.class)
              .hasMessageContaining("Weak JWT signing key");
        }

        @Test
        @DisplayName("F2-3: Access tokens always carry iat, exp (5 min), jti, iss, and type")
        void accessTokenHasFiveMinuteExpiryAndRequiredClaims() {
            String token = jwtService.generateAccessToken("alice", List.of("ROLE_USER"));
            Claims claims = jwtService.validateAccessToken(token);

            assertThat(claims.getId()).isNotBlank();
            assertThat(claims.getIssuer()).isEqualTo(jwtProperties.issuer());
            assertThat(claims.get(HardenedJwtService.CLAIM_TYPE, String.class)).isEqualTo("access");
            assertThat(Duration.between(claims.getIssuedAt().toInstant(), claims.getExpiration().toInstant()))
                    .isEqualTo(Duration.ofMinutes(5));
        }

        @Test
        @DisplayName("F2-4: Raw JWT tokens and secret are NEVER written to logs")
        void tokensAndSecretsNeverLogged(CapturedOutput output) throws Exception {
            String token = jwtService.generateAccessToken("alice", List.of("ROLE_USER"));
            mockMvc.perform(get("/api/orders/my")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                    .andExpect(status().isOk());

            // Also test rejected tampered token logging path
            String tampered = token.substring(0, token.length() - 2) + (token.endsWith("AA") ? "BB" : "AA");
            mockMvc.perform(get("/api/orders/my")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tampered))
                    .andExpect(status().isUnauthorized());

            assertThat(output.getAll())
                    .doesNotContain(token)
                    .doesNotContain(tampered)
                    .doesNotContain(jwtProperties.secret());
        }

        @Test
        @DisplayName("F2-5: Rejects expired, tampered, alg:none, and wrong-type tokens")
        void rejectsInvalidTokens() throws Exception {
            Instant issued = Instant.now().minus(Duration.ofMinutes(10));
            String expired = Jwts.builder()
                    .id(UUID.randomUUID().toString())
                    .issuer(jwtProperties.issuer())
                    .subject("alice")
                    .claim(HardenedJwtService.CLAIM_TYPE, "access")
                    .claim(HardenedJwtService.CLAIM_ROLES, List.of("ROLE_USER"))
                    .issuedAt(Date.from(issued))
                    .expiration(Date.from(issued.plus(Duration.ofMinutes(5))))
                    .signWith(signingKey(), Jwts.SIG.HS256)
                    .compact();

            mockMvc.perform(get("/api/orders/my")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + expired))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Token has expired"));

            String noneHeader = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString("{\"alg\":\"none\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
            String nonePayload = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString("{\"sub\":\"admin\",\"roles\":[\"ROLE_ADMIN\"],\"type\":\"access\"}".getBytes(StandardCharsets.UTF_8));
            mockMvc.perform(get("/api/orders")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + noneHeader + "." + nonePayload + "."))
                    .andExpect(status().isUnauthorized());

            String refresh = jwtService.generateRefreshToken("alice", List.of("ROLE_USER"));
            mockMvc.perform(get("/api/orders/my")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + refresh))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("F2-6: Revoked jti is rejected immediately")
        void revokedTokenRejected() {
            String token = jwtService.generateAccessToken("alice", List.of("ROLE_USER"));
            Claims claims = jwtService.validateAccessToken(token);
            revocationService.revoke(claims.getId(), claims.getExpiration().toInstant());

            assertThatThrownBy(() -> jwtService.validateAccessToken(token))
                    .isInstanceOf(InvalidTokenException.class)
                    .hasMessageContaining("revoked");
        }
    }

    @Nested
    @DisplayName("Config 3 Fixes — Ownership (No IDOR), RBAC, Mass Assignment, Safe Errors")
    class Config3Tests {

        @Test
        @DisplayName("F3-1 & F3-2: Prevents IDOR on GET and DELETE /api/orders/{id}")
        void ownershipCheckPreventsIdor() throws Exception {
            String aliceToken = jwtService.generateAccessToken("alice", List.of("ROLE_USER"));
            String bobToken = jwtService.generateAccessToken("bob", List.of("ROLE_USER"));
            String adminToken = jwtService.generateAccessToken("admin", List.of("ROLE_ADMIN"));

            // Alice can read her own order (id=1)
            mockMvc.perform(get("/api/orders/1")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + aliceToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.owner").value("alice"));

            // Bob gets 403 reading or deleting Alice's order (id=1)
            mockMvc.perform(get("/api/orders/1")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + bobToken))
                    .andExpect(status().isForbidden());
            mockMvc.perform(delete("/api/orders/1")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + bobToken))
                    .andExpect(status().isForbidden());

            // Admin override works on GET
            mockMvc.perform(get("/api/orders/1")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("F3-3: GET /api/orders (all orders) requires ROLE_ADMIN")
        void listAllOrdersRequiresAdmin() throws Exception {
            String aliceToken = jwtService.generateAccessToken("alice", List.of("ROLE_USER"));
            String adminToken = jwtService.generateAccessToken("admin", List.of("ROLE_ADMIN"));

            mockMvc.perform(get("/api/orders")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + aliceToken))
                    .andExpect(status().isForbidden());

            mockMvc.perform(get("/api/orders")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("F3-4: Mass assignment ignored — owner and status stay server-controlled")
        void massAssignmentPrevented() throws Exception {
            String aliceToken = jwtService.generateAccessToken("alice", List.of("ROLE_USER"));

            mockMvc.perform(post("/api/orders")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + aliceToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "itemName": "Mechanical Keyboard",
                                      "quantity": 1,
                                      "owner": "admin",
                                      "status": "PAID"
                                    }
                                    """))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.owner").value("alice"))
                    .andExpect(jsonPath("$.status").value("CREATED"));
        }
    }
}
