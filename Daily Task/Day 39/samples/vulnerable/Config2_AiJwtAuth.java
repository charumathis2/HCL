/*
 * ============================================================================
 * VULNERABLE SAMPLE #2 — DO NOT DEPLOY OR PLACE ON ACTIVE CLASSPATH
 * Simulated AI-generated JWT service + filter for Day 39 Flaw Hunt.
 * Remediated versions:
 *   - src/main/java/com/hcl/day39/security/HardenedJwtService.java
 *   - src/main/java/com/hcl/day39/security/HardenedJwtAuthenticationFilter.java
 * ============================================================================
 */
package samples.vulnerable;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;

public class Config2_AiJwtAuth {

    private static final Logger log = LoggerFactory.getLogger(Config2_AiJwtAuth.class);

    // FLAW F2-1: Hard-coded signing secret committed to Git
    // FLAW F2-2: Weak secret (only 11 bytes / 88 bits — far below 256-bit HS256 requirement)
    private static final String SECRET = "secret12345";

    private final ObjectMapper mapper = new ObjectMapper();

    public String generateToken(String username, String role) {
        // FLAW F2-3: No expiration (exp), no issuedAt (iat), no unique ID (jti), no token type!
        String token = Jwts.builder()
                .subject(username)
                .claim("role", role)
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .compact();

        // FLAW F2-4: Raw JWT token AND signing secret written to application logs!
        log.info("Issued JWT token={} for user={} signed with secret={}", token, username, SECRET);
        return token;
    }

    public class AiJwtFilter extends OncePerRequestFilter {

        @Override
        protected void doFilterInternal(
                HttpServletRequest request,
                HttpServletResponse response,
                FilterChain filterChain
        ) {
            try {
                String authHeader = request.getHeader("Authorization");
                // FLAW F2-4: Logs raw Bearer token from Authorization header
                log.debug("Incoming Authorization header: {}", authHeader);

                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    // FLAW F2-5: Decodes payload directly WITHOUT verifying signature, alg, issuer, or token type!
                    //            Allows complete forgery and alg:none bypass.
                    // FLAW F2-6: No jti revocation check — logged-out tokens stay valid forever!
                    String[] parts = token.split("\\.");
                    String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
                    Map<?, ?> claims = mapper.readValue(payloadJson, Map.class);
                    String user = String.valueOf(claims.get("sub"));

                    var auth = new UsernamePasswordAuthenticationToken(user, null, List.of());
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
                filterChain.doFilter(request, response);
            } catch (Exception ignored) {
                // FLAW F2-6: Silently swallows exceptions and lets request proceed unlogged!
            }
        }
    }
}
