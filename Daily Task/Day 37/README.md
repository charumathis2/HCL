# Day 37 – Authentication & Authorization (Books API)

## Task Metadata

| Field | Value |
|---|---|
| **Week** | 7 |
| **Sprint** | 4 |
| **Module(s)** | 7 |
| **Topic** | Authentication & Authorization |
| **TOC Sub-topics Covered** | Concepts; Spring Security filter chain; security configuration and implementation |
| **Key Concepts (session)** | AuthN vs AuthZ; `SecurityFilterChain` bean; `UserDetailsService`; `PasswordEncoder` (BCrypt); role vs authority; method security (`@PreAuthorize`); CSRF and CORS basics |
| **Daily Hands-on Task** | Secure the Books API: in-DB users with BCrypt, roles `USER`/`ADMIN`, URL-based and `@PreAuthorize` rules, custom `401`/`403` JSON responses. |
| **Deliverable** | Security config + tests in Postman |
| **Git Commit** | `day-37: authentication-authorization` |
| **Done When** | Each role gets exactly the access it should |

> **Scope Note:** This folder covers **only the Daily Hands-on Task** column (securing the `books-api` service). The Project Task column (*"Create your auth-service (users, roles from your project) and secure your domain service endpoints by role."*) is intentionally excluded.

---

## Key Concepts Implemented

| Concept | Implementation in `Day 37` |
|---|---|
| **AuthN vs AuthZ** | Authentication verifies DB user credentials via HTTP Basic + `BCryptPasswordEncoder`; authorization enforces `USER` / `ADMIN` access rules. |
| **`SecurityFilterChain` bean** | [`SecurityConfig.java`](./src/main/java/com/hcl/booksapi/security/SecurityConfig.java) defines public Swagger paths, URL-based HTTP method/path rules, stateless sessions, CORS, CSRF, and exception handlers. |
| **In-DB `UserDetailsService`** | [`CustomUserDetailsService.java`](./src/main/java/com/hcl/booksapi/security/CustomUserDetailsService.java) loads `AppUser` and `Role` entities created by Flyway [`V5__create_users_and_roles_tables.sql`](./src/main/resources/db/migration/V5__create_users_and_roles_tables.sql). |
| **BCrypt `PasswordEncoder`** | `BCryptPasswordEncoder` hashes passwords on seed in [`DataInitializer.java`](./src/main/java/com/hcl/booksapi/security/DataInitializer.java) and verifies them on every login. |
| **Role vs Authority** | DB stores `ROLE_USER` / `ROLE_ADMIN` as `SimpleGrantedAuthority`; `hasRole('ADMIN')` automatically checks the `ROLE_ADMIN` authority. |
| **Method Security (`@PreAuthorize`)** | `@EnableMethodSecurity` + `@PreAuthorize` annotations on [`BookController.java`](./src/main/java/com/hcl/booksapi/controller/BookController.java) and [`PublisherController.java`](./src/main/java/com/hcl/booksapi/controller/PublisherController.java) provide defense-in-depth alongside URL rules. |
| **CSRF & CORS** | CSRF is disabled because this REST API is stateless (`SessionCreationPolicy.STATELESS`) without cookie-based browser sessions; CORS explicitly allowlists origins from `app.cors.allowed-origins`. |
| **Custom `401` / `403` JSON** | [`CustomAuthenticationEntryPoint.java`](./src/main/java/com/hcl/booksapi/security/CustomAuthenticationEntryPoint.java) (`401`) and [`CustomAccessDeniedHandler.java`](./src/main/java/com/hcl/booksapi/security/CustomAccessDeniedHandler.java) (`403`) + `GlobalExceptionHandler` for `@PreAuthorize` `AccessDeniedException` all return RFC 7807 `application/problem+json`. |

---

## Role Access Matrix

| Endpoint(s) | Unauthenticated | `ROLE_USER` | `ROLE_ADMIN` |
|---|---|---|---|
| `GET /swagger-ui/**`, `/v3/api-docs/**` | `200` (public) | `200` | `200` |
| `GET /api/v1/books/**`, `/api/v1/authors/**`, `/api/v1/publishers/**` | `401` JSON | `200` | `200` |
| `POST /api/v1/books/{id}/borrow` | `401` JSON | `200` | `200` |
| `POST`, `PUT`, `PATCH`, `DELETE` on `/api/v1/books/**` & `/api/v1/publishers/**` | `401` JSON | `403` JSON | Allowed (`201`/`200`/`204`) |

---

## Files & Deliverables

- [`src/main/java/com/hcl/booksapi/security/`](./src/main/java/com/hcl/booksapi/security/) — `SecurityConfig`, `CustomUserDetailsService`, `CustomAuthenticationEntryPoint`, `CustomAccessDeniedHandler`, `DataInitializer`
- [`src/main/resources/db/migration/V5__create_users_and_roles_tables.sql`](./src/main/resources/db/migration/V5__create_users_and_roles_tables.sql) — `roles`, `users`, `user_roles` tables + role seeds
- [`postman/Day37_Books_API_Security.postman_collection.json`](./postman/Day37_Books_API_Security.postman_collection.json) — 12 Postman requests testing `200`/`201`/`204`/`401`/`403` with collection variables (zero hardcoded secrets)
- [`security_output.txt`](./security_output.txt) — captured `mvn package` test output, Flyway `V5` migration log, and live RBAC verification table
- [`openapi.json`](./openapi.json) — live OpenAPI spec exported with `basicAuth` security scheme

---

## Running Locally & Testing in Postman

1. Set environment variables (no hardcoded passwords in Git):
   ```powershell
   $env:DB_URL="jdbc:mysql://localhost:3306/books_db"
   $env:DB_USERNAME="root"
   $env:DB_PASSWORD="<your-mysql-password>"
   $env:APP_USER_PASSWORD="<choose-user-password>"
   $env:APP_ADMIN_PASSWORD="<choose-admin-password>"
   mvn spring-boot:run
   ```
2. Import `postman/Day37_Books_API_Security.postman_collection.json` into Postman, fill `userPassword` and `adminPassword` in **Collection Variables**, and run the collection.
3. Or open Swagger UI at `http://localhost:8080/swagger-ui.html` and click **Authorize** (`basicAuth`).
