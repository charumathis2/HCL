# Day 39 — AI Integration (Security): Flaw Hunt Report

## Executive Summary

This report documents a structured security review (**Flaw Hunt**) of **3 AI-generated Spring Security configurations**, identifying **18 planted security flaws** across authentication, JWT cryptography, CSRF, CORS, security headers, logging hygiene, authorization (IDOR), mass assignment, and error handling — along with verified, tested remediations for every flaw.

> **Sample Note:** Because trainer-provided config files were not present in the local workspace, 3 realistic AI-generated Java samples were placed in [`samples/vulnerable/`](./samples/vulnerable/) reproducing every flaw category listed in the Day 39 curriculum. If trainer files are provided separately, they can be appended using the same template.

| Config Reviewed | Focus Area | Critical | High | Medium | Total | Fixed & Tested |
|---|---|---:|---:|---:|---:|---:|
| [`Config1_AiWebSecurityConfig.java`](./samples/vulnerable/Config1_AiWebSecurityConfig.java) | Web Security, CSRF, CORS, Headers, Credentials | 3 | 2 | 1 | **6** | Yes |
| [`Config2_AiJwtAuth.java`](./samples/vulnerable/Config2_AiJwtAuth.java) | JWT Secret, Weak Key, Expiry, Logging, Parsing | 4 | 2 | 0 | **6** | Yes |
| [`Config3_AiOrderController.java`](./samples/vulnerable/Config3_AiOrderController.java) | Ownership (IDOR), RBAC, Mass Assignment, Errors | 3 | 2 | 1 | **6** | Yes |
| **Total** | | **10** | **6** | **2** | **18** | **18 / 18** |

---

## Config 1 — `Config1_AiWebSecurityConfig.java`

**Remediated file:** [`src/main/java/com/hcl/day39/config/HardenedSecurityConfig.java`](./src/main/java/com/hcl/day39/config/HardenedSecurityConfig.java)

| ID | Severity | Flaw | CWE / OWASP | Exploit / Impact | Fix Applied |
|---|---|---|---|---|---|
| `F1-1` | **Critical** | Broad `permitAll()` on `/api/**`, `/admin/**`, `/actuator/**`, and `anyRequest().permitAll()` | CWE-862 / A01:2021 Broken Access Control | Complete authentication bypass on all API, admin, and actuator endpoints | Explicit least-privilege rules: only `/auth/login`, `/auth/refresh`, `/actuator/health` are public; `/api/admin/**`, `/admin/**`, `/actuator/**` require `ROLE_ADMIN`; `anyRequest().authenticated()` |
| `F1-2` | **High** | `csrf.disable()` globally on a stateful `formLogin()` app | CWE-352 / A01:2021 | Attackers can forge cross-site POST/PUT/DELETE requests using victim session cookies | Split into 2 explicit chains: `@Order(1)` stateless Bearer-JWT chain (`/api/**`, `/auth/**`) where CSRF is intentionally disabled (no cookies), and `@Order(2)` stateful web chain (`/**`) with **CSRF enabled** |
| `F1-3` | **Critical** | `NoOpPasswordEncoder.getInstance()` | CWE-256 / A02:2021 Cryptographic Failures | Passwords stored and compared in plaintext; database leak exposes every credential | Replaced with `BCryptPasswordEncoder` |
| `F1-4` | **Critical** | Hard-coded admin credentials (`"Admin@12345"`) in Java source | CWE-798 / A07:2021 | Credentials permanently leaked in Git history and compiled artifacts | Removed hard-coded credentials from source code; externalize user provisioning to database/env vars |
| `F1-5` | **High** | CORS `allowedOriginPatterns("*")` + `allowedMethods("*")` + `allowCredentials(true)` | CWE-942 / A05:2021 Security Misconfiguration | Any malicious site can issue credentialed cross-origin requests and read responses | Explicit origin allowlist from `app.cors.allowed-origins` (rejects `*`), restricted methods and headers |
| `F1-6` | **Medium** | `frameOptions().disable()` and `contentTypeOptions().disable()` | CWE-1021 / A05:2021 | Enables clickjacking and MIME-sniffing XSS attacks | Enabled `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`, `Content-Security-Policy: default-src 'self'`, HSTS |

---

## Config 2 — `Config2_AiJwtAuth.java`

**Remediated files:**
- [`src/main/java/com/hcl/day39/security/HardenedJwtService.java`](./src/main/java/com/hcl/day39/security/HardenedJwtService.java)
- [`src/main/java/com/hcl/day39/security/HardenedJwtAuthenticationFilter.java`](./src/main/java/com/hcl/day39/security/HardenedJwtAuthenticationFilter.java)
- [`src/main/java/com/hcl/day39/security/TokenRevocationService.java`](./src/main/java/com/hcl/day39/security/TokenRevocationService.java)

| ID | Severity | Flaw | CWE / OWASP | Exploit / Impact | Fix Applied |
|---|---|---|---|---|---|
| `F2-1` | **Critical** | Hard-coded JWT signing secret in source (`private static final String SECRET = ...`) | CWE-798 / A02:2021 | Anyone with repo access can forge arbitrary admin JWTs | Externalized to `JWT_SECRET` environment variable via `@ConfigurationProperties` (`JwtProperties`); no default secret in `application.yml` |
| `F2-2` | **Critical** | Weak 11-byte (88-bit) HMAC key (`"secret12345"`) | CWE-326 / A02:2021 | Easily brute-forced offline to recover signing key | Fail-fast validation in `buildValidatedKey(...)`: rejects missing secrets or keys `< 32 bytes (256 bits)` |
| `F2-3` | **High** | No token expiration (`exp`), `iat`, `jti`, or `type` claims | CWE-613 / A07:2021 | Stolen tokens stay valid forever; access/refresh confusion possible | Mandatory `iat`, `exp` (`PT5M` access, `P1D` refresh), `iss`, unique `jti`, and `type` (`"access"` / `"refresh"`) claims |
| `F2-4` | **High** | Raw JWT token, `Authorization` header, and signing secret logged | CWE-532 / A09:2021 Logging Failures | Anyone with log access can impersonate users or forge tokens | Logs only non-sensitive metadata (`jti`, `subject`, `expiresAt`, route, failure reason) — proven via `OutputCaptureExtension` test |
| `F2-5` | **Critical** | Manual Base64 payload decoding without verifying signature, algorithm, issuer, or token type | CWE-347 / A07:2021 | Trivial forgery of `sub`/`role` and `alg: none` bypass | Strict JJWT parser `verifyWith(signingKey).requireIssuer(...).parseSignedClaims(token)` + `type == "access"` verification |
| `F2-6` | **Critical** | No revocation check (`jti` blacklist) and empty `catch (Exception ignored)` | CWE-613 / CWE-755 | Logged-out tokens remain usable; authentication failures vanish silently | Checks `TokenRevocationService.isRevoked(jti)`, clears `SecurityContextHolder`, logs warning, and fails closed with JSON `401 Unauthorized` |

---

## Config 3 — `Config3_AiOrderController.java`

**Remediated files:**
- [`src/main/java/com/hcl/day39/controller/HardenedOrderController.java`](./src/main/java/com/hcl/day39/controller/HardenedOrderController.java)
- [`src/main/java/com/hcl/day39/dto/CreateOrderRequest.java`](./src/main/java/com/hcl/day39/dto/CreateOrderRequest.java)
- [`src/main/java/com/hcl/day39/exception/GlobalExceptionHandler.java`](./src/main/java/com/hcl/day39/exception/GlobalExceptionHandler.java)

| ID | Severity | Flaw | CWE / OWASP | Exploit / Impact | Fix Applied |
|---|---|---|---|---|---|
| `F3-1` | **Critical** | Missing ownership check (IDOR) on `GET /api/orders/{id}` | CWE-639 / A01:2021 | Any authenticated user can read other users' orders by enumerating IDs | `assertOwnerOrAdmin(order, authentication)` returns `403 Forbidden` unless `order.owner() == auth.getName()` or `ROLE_ADMIN` |
| `F3-2` | **Critical** | Missing ownership check (IDOR) on `DELETE /api/orders/{id}` | CWE-639 / A01:2021 | Any authenticated user can delete other users' orders | Same `assertOwnerOrAdmin` check enforced before deletion |
| `F3-3` | **High** | Missing role check on `GET /api/orders` (returns all users' orders) | CWE-862 / A01:2021 | Regular user dumps the entire orders table | `@PreAuthorize("hasRole('ADMIN')")` on `GET /api/orders`; added `GET /api/orders/my` scoped to authenticated user |
| `F3-4` | **Critical** | Mass assignment via unvalidated `Map<String, Object>` (`owner`, `status`, `id` caller-controlled) | CWE-915 / A04:2021 | Caller can create orders owned by `admin` or set `status: "PAID"` | Replaced with strict `CreateOrderRequest` record containing only validated `itemName` and `quantity`; `owner` and `status` are server-assigned |
| `F3-5` | **High** | Raw `Authorization` header and unvalidated body logged | CWE-532 / A09:2021 | Leaks bearer tokens and sensitive payload fields to log aggregators | Removed raw header/body logging; logs only `orderId` and `actor` |
| `F3-6` | **Medium** | Returns `ex.toString()` and stack trace in HTTP 500 JSON | CWE-209 / A05:2021 | Reveals class names, library versions, and internal code paths | `GlobalExceptionHandler` returns generic JSON error (`"An unexpected error occurred"`) with `server.error.include-stacktrace: never` |

---

## Automated Verification Summary

Executed via `mvn test` in [`FlawHuntSecurityVerificationTest.java`](./src/test/java/com/hcl/day39/FlawHuntSecurityVerificationTest.java):

- **Config 1 (`Config1Tests`)**
  - Unauthenticated access to `/api/orders`, `/api/orders/1`, `/admin/dashboard` denied
  - Cookie/session route `POST /web/action` rejects missing CSRF token (`403`) and accepts valid CSRF token (`200`)
  - `PasswordEncoder` produces BCrypt `$2...` hashes
  - CORS allows `https://app.example.com` and rejects `https://evil.attacker.com` (`403`)
  - Security headers (`X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`, `Content-Security-Policy: default-src 'self'`) verified
- **Config 2 (`Config2Tests`)**
  - Blank and 11-byte weak secrets fail fast with `IllegalStateException`
  - Issued access tokens contain `iat`, `exp` (`PT5M`), `jti`, `iss`, and `type="access"`
  - `OutputCaptureExtension` confirms neither valid tokens, tampered tokens, nor the secret key ever appear in application logs
  - Expired, `alg: none`, and wrong-type (refresh) tokens rejected with `401`
  - Revoked `jti` rejected immediately
- **Config 3 (`Config3Tests`)**
  - `alice` reads her own order (`200`), `bob` gets `403` reading or deleting `alice`'s order, `admin` override succeeds (`200`)
  - `GET /api/orders` returns `403` for `alice` and `200` for `admin`
  - Mass-assignment payload (`"owner":"admin","status":"PAID"`) is ignored; saved order has `owner="alice"` and `status="CREATED"`

---

## Reusable AI-Generated Security Code Checklist

Before merging any Copilot / LLM-generated Spring Security code:

1. No broad `permitAll()` or `anyRequest().permitAll()` — default deny / `authenticated()`.
2. CSRF disabled **only** on stateless `Authorization: Bearer` chains — never blindly on cookie/session apps.
3. Zero hard-coded secrets, API keys, or admin passwords; secrets loaded from env/vault.
4. HMAC keys >= 256 bits (32 bytes) with fail-fast startup validation.
5. JWTs always include `iat`, short `exp` (e.g. 5m), `iss`, `jti`, and `type`, and are parsed with strict signature verification.
6. Zero raw tokens, passwords, or `Authorization` headers in logs or exception messages.
7. Every `{id}` endpoint verifies ownership (`owner == principal` or admin role) to prevent IDOR.
8. Strict DTOs on all write endpoints to block mass assignment.
9. Explicit CORS allowlist (no `*` with `allowCredentials(true)`).
10. Security headers (`DENY`, `nosniff`, CSP, HSTS) and generic error responses enabled.
