# Day 38 – JWT Authentication (Books API)

## Task Metadata

| Field | Value |
|---|---|
| **Week** | 7 |
| **Sprint** | 4 |
| **Module(s)** | 7 |
| **Topic** | JWT Authentication |
| **TOC Sub-topics Covered** | Token structure; login flow; token validation; stateless auth; refresh tokens |
| **Key Concepts (session)** | JWT header/payload/signature; signing keys; login → access token → `Authorization` header; `OncePerRequestFilter` validation; short-lived access + refresh tokens; logout via revocation list |
| **Daily Hands-on Task** | Implement `/auth/login`, `/auth/refresh`, `/auth/logout` with JWT; a JWT filter; expire access tokens in 5 minutes and prove refresh works; reject tampered tokens. |
| **Deliverable** | Auth flow sequence diagram + Postman tests |
| **Git Commit** | `day-38: jwt-authentication` |
| **Done When** | Tampered/expired tokens rejected; refresh works |

> **Scope Note:** This folder covers **only the Daily Hands-on Task** column (JWT auth on `books-api`). The Project Task column (*"Add JWT login/refresh/logout to your auth-service and ownership checks (no IDOR) in your domain services."*) is intentionally excluded.

---

## Deliverables & Key Files

| Path | Purpose |
|---|---|
| [`AUTH_FLOW_DIAGRAM.md`](./AUTH_FLOW_DIAGRAM.md) | Mermaid sequence diagram (login, Bearer validation, tampered/expired rejection, refresh rotation, logout revocation) + JWT structure |
| [`postman/Day38_Books_API_JWT.postman_collection.json`](./postman/Day38_Books_API_JWT.postman_collection.json) | 13 Postman requests with `pm.test(...)` assertions using collection variables (no hardcoded passwords) |
| [`jwt_output.txt`](./jwt_output.txt) | Captured `mvn package` test results, Flyway `V6` migration log, and live end-to-end JWT verification |
| [`openapi.json`](./openapi.json) | Live OpenAPI 3 specification exported with `bearerAuth` (`JWT`) security scheme |
| `src/main/java/com/hcl/booksapi/security/` | `JwtService`, `JwtAuthenticationFilter` (`OncePerRequestFilter`), `SecurityConfig`, `CustomUserDetailsService`, `CustomAuthenticationEntryPoint`, `CustomAccessDeniedHandler`, `DataInitializer` |
| `src/main/java/com/hcl/booksapi/controller/AuthController.java` | `POST /auth/login`, `POST /auth/refresh`, `POST /auth/logout` |
| `src/main/resources/db/migration/V6__create_jwt_tokens_tables.sql` | `refresh_tokens` and `revoked_access_tokens` tables |

---

## Running Locally & Testing in Postman

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/books_db"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="<your-mysql-password>"
$env:APP_USER_PASSWORD="<choose-user-password>"
$env:APP_ADMIN_PASSWORD="<choose-admin-password>"
# Optional persistent Base64 256-bit+ key (otherwise an ephemeral HS256 key is generated at startup):
# $env:JWT_SECRET="<base64-32-byte-secret>"
mvn spring-boot:run
```

Then import `postman/Day38_Books_API_JWT.postman_collection.json`, set `userPassword` / `adminPassword` in Collection Variables, and run the collection (or click **Authorize → bearerAuth** in Swagger UI at `http://localhost:8080/swagger-ui.html`).
