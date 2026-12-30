# JWT Authentication Flow — Sequence Diagram

```mermaid
sequenceDiagram
    autonumber
    actor Client as Client (Postman / Swagger UI)
    participant Filter as JwtAuthenticationFilter
    participant AuthCtrl as AuthController (/auth/*)
    participant AuthSvc as AuthService
    participant DB as MySQL (users, refresh_tokens, revoked_access_tokens)
    participant API as BookController / PublisherController

    Note over Client,DB: 1. Login Flow
    Client->>AuthCtrl: POST /auth/login (username, password)
    AuthCtrl->>AuthSvc: login(request)
    AuthSvc->>DB: Load user + verify BCrypt password
    DB-->>AuthSvc: AppUser + ROLE_USER / ROLE_ADMIN
    AuthSvc->>DB: Persist refresh token (7d TTL)
    AuthSvc-->>Client: 200 OK (accessToken 5m, refreshToken 7d, Bearer, expiresInSeconds=300)

    Note over Client,API: 2. Accessing Protected Resource
    Client->>Filter: GET /api/v1/books (Authorization: Bearer <accessToken>)
    Filter->>Filter: Verify HS256 signature, expiry, type="access"
    Filter->>DB: existsByJti(jti) in revoked_access_tokens
    DB-->>Filter: false (not revoked)
    Filter->>DB: loadUserByUsername(sub)
    Filter->>API: Forward with SecurityContext authentication
    API-->>Client: 200 OK (BookResponse[]) or 403 Forbidden (if USER hits ADMIN route)

    Note over Client,DB: 3. Tampered or Expired Access Token
    Client->>Filter: GET /api/v1/books (Authorization: Bearer <tampered-or-expired>)
    Filter->>Filter: JwtException / ExpiredJwtException thrown
    Filter-->>Client: 401 Unauthorized (application/problem+json)

    Note over Client,DB: 4. Token Refresh & Rotation (after 5-min access expiry)
    Client->>AuthCtrl: POST /auth/refresh (refreshToken)
    AuthCtrl->>AuthSvc: refresh(request)
    AuthSvc->>AuthSvc: Verify HS256 signature, expiry, type="refresh"
    AuthSvc->>DB: Check refresh_tokens exists, not revoked, not expired
    AuthSvc->>DB: Mark old refresh token revoked=true, save new refresh token
    AuthSvc-->>Client: 200 OK (new accessToken 5m, new refreshToken 7d)

    Note over Client,DB: 5. Logout (Revocation List)
    Client->>Filter: POST /auth/logout (Bearer <accessToken> + body refreshToken)
    Filter->>AuthCtrl: Authenticated request forwarded
    AuthCtrl->>AuthSvc: logout(authHeader, refreshToken)
    AuthSvc->>DB: Insert access token JTI into revoked_access_tokens
    AuthSvc->>DB: Mark refresh token revoked=true
    AuthSvc-->>Client: 200 OK ("Logged out successfully")
    Client->>Filter: GET /api/v1/books (old revoked accessToken)
    Filter->>DB: existsByJti(jti) -> true
    Filter-->>Client: 401 Unauthorized ("Access token has been revoked.")
```

## JWT Structure (3 Base64URL Segments)

1. **Header:** `{"alg": "HS256", "typ": "JWT"}`
2. **Payload (Access Token Claims):**
   - `jti` — unique UUID used for logout revocation
   - `sub` — authenticated username
   - `type` — `"access"` (prevents refresh tokens from being accepted as Bearer access tokens)
   - `roles` — e.g. `["ROLE_USER"]` or `["ROLE_ADMIN", "ROLE_USER"]`
   - `iat` / `exp` — issued-at and expiration (`exp - iat = 300s` = **5 minutes**)
3. **Signature:** `HMACSHA256(base64Url(header) + "." + base64Url(payload), secretKey)`
