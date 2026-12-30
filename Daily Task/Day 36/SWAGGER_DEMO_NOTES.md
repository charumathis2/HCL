# Swagger Demo Notes — Sprint 3 Review (5-Minute Walkthrough)

- **Service:** `books-api` (`com.hcl:books-api:1.0.0`)
- **Stack:** Java 21, Spring Boot 3.5.6, Spring Data JPA, MySQL 8.0, Flyway (`V1`–`V4`), Springdoc OpenAPI 2.8.9
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **Live OpenAPI Spec Export:** [`openapi.json`](./openapi.json) (captured from `GET /v3/api-docs`)

---

## 5-Minute Demo Script

| Time | Segment | What to Show in Swagger UI |
|---|---|---|
| **0:00 – 0:45** | Intro & Docs Overview | Show `OpenApiConfig` header (*Books Management API v1.0.0*), both resource tags (**Books Management** and **Publishers Management**), and the `application/problem+json` error schema. |
| **0:45 – 2:00** | Books CRUD & Validation | Run `POST /api/v1/books` (`201` + `Location` header) → repeat same ISBN (`409 Conflict`) → omit `totalCopies` (`400 Validation Failed`). |
| **2:00 – 3:15** | JPA Queries, Pagination & Borrow | Show `GET /api/v1/books/page` (`sortBy=title`), invalid `sortBy` (`400`), `GET /api/v1/books/search?keyword=...` (title/author/category JPQL), XML `Accept: application/xml`, and `POST /api/v1/books/{id}/borrow` (JSON `BorrowBookResponse` inside `@Transactional` with `@Version`). |
| **3:15 – 4:15** | Publishers Module & Cleanup | Run `POST /api/v1/publishers` (`201` + `Location`), duplicate email (`409`), `GET /api/v1/publishers` paginated, `PUT`, and `DELETE` (`204`) for both demo records. |
| **4:15 – 5:00** | Wrap-up & Q&A | Summarize Flyway `V1`–`V4` + `ddl-auto=validate`, externalized DB env vars, and `mvn test` (`22/22` passing). |

---

## Live Endpoint Verification Results (`localhost:8080` + MySQL 8.0)

| # | Check | Method | Path | Expected | Actual | Result | Notes |
|---|---|---|---|---|---|---|---|
| 1 | Swagger UI | `GET` | `/swagger-ui/index.html` | 200 | 200 | **PASS** | Interactive UI reachable |
| 2 | OpenAPI JSON | `GET` | `/v3/api-docs` | 200 | 200 | **PASS** | Exported to `Day 36/openapi.json` |
| 3 | Create Book | `POST` | `/api/v1/books` | 201 | 201 | **PASS** | Returned `Location` header |
| 4 | Duplicate Book ISBN | `POST` | `/api/v1/books` | 409 | 409 | **PASS** | `DuplicateResourceException` → `ProblemDetail` |
| 5 | Missing `totalCopies` | `POST` | `/api/v1/books` | 400 | 400 | **PASS** | `@NotNull` validation triggered |
| 6 | List Books (JSON) | `GET` | `/api/v1/books` | 200 | 200 | **PASS** | Typed `BookResponse[]` |
| 7 | List Books (XML) | `GET` | `/api/v1/books` | 200 | 200 | **PASS** | `jackson-dataformat-xml` verified |
| 8 | Get Book by ID | `GET` | `/api/v1/books/{id}` | 200 | 200 | **PASS** | `JOIN FETCH` author loaded |
| 9 | Missing Book | `GET` | `/api/v1/books/999999` | 404 | 404 | **PASS** | `ResourceNotFoundException` → `ProblemDetail` |
| 10 | Paginated Books | `GET` | `/api/v1/books/page` | 200 | 200 | **PASS** | `sortBy=title&direction=asc` |
| 11 | Invalid Sort Param | `GET` | `/api/v1/books/page?sortBy=badCol` | 400 | 400 | **PASS** | Allowlist blocked bad field |
| 12 | JPQL Search (by Author) | `GET` | `/api/v1/books/search?keyword=Demo%20Author` | 200 | 200 | **PASS** | Matches title, author, or category |
| 13 | Derived Query Search | `GET` | `/api/v1/books/search/author?name=Demo` | 200 | 200 | **PASS** | `@EntityGraph` prevents N+1 |
| 14 | Missing Author Books | `GET` | `/api/v1/authors/999999/books` | 404 | 404 | **PASS** | Distinguishes missing author vs empty list |
| 15 | Update Book | `PUT` | `/api/v1/books/{id}` | 200 | 200 | **PASS** | Full update including `isbn` |
| 16 | Patch Book | `PATCH` | `/api/v1/books/{id}` | 200 | 200 | **PASS** | Partial update + copy invariant |
| 17 | Borrow Book | `POST` | `/api/v1/books/{id}/borrow` | 200 | 200 | **PASS** | Returned typed JSON `BorrowBookResponse` |
| 18 | Delete Book (cleanup) | `DELETE` | `/api/v1/books/{id}` | 204 | 204 | **PASS** | Smoke-test record removed |
| 19 | Create Publisher | `POST` | `/api/v1/publishers` | 201 | 201 | **PASS** | Returned `Location` header |
| 20 | Duplicate Publisher Email | `POST` | `/api/v1/publishers` | 409 | 409 | **PASS** | `DuplicateResourceException` → `ProblemDetail` |
| 21 | List Publishers | `GET` | `/api/v1/publishers` | 200 | 200 | **PASS** | Paginated & allowlist-sorted |
| 22 | Get Publisher by ID | `GET` | `/api/v1/publishers/{id}` | 200 | 200 | **PASS** | Verified after re-run using `$pubId` (avoiding read-only `$PID`) |
| 23 | Update Publisher | `PUT` | `/api/v1/publishers/{id}` | 200 | 200 | **PASS** | Unique email check excludes self |
| 24 | Delete Publisher (cleanup) | `DELETE` | `/api/v1/publishers/{id}` | 204 | 204 | **PASS** | Smoke-test record removed |

**Total:** `24 / 24` **PASS** (demo book and publisher deleted cleanly after verification; `books_db` left at Flyway `v4`).

---

## Sprint Review Q&A (2 Practice Questions & Answers)

### Q1: How do you prevent N+1 queries and handle concurrent borrows in `books-api`?
**Answer:**
- `Book.author` uses `FetchType.LAZY` so associations aren't loaded unnecessarily. On list/search endpoints that map `book.getAuthor().getName()`, `BookRepository` uses `@EntityGraph(attributePaths = "author")` (`findAll()`, `findAll(Pageable)`, `findByAuthor_NameContainingIgnoreCase`, `findByAuthor_Id`) and `JOIN FETCH` (`findByIdWithAuthor`, `searchBooks`) to fetch books and authors in a single SQL query.
- For concurrent borrows, `Book` defines an `@Version` column (added via Flyway `V2`). `BookService.borrowBook()` runs inside `@Transactional`, and if two requests update the same row concurrently, Hibernate throws `ObjectOptimisticLockingFailureException`, which `GlobalExceptionHandler` translates into `409 Conflict` (`ProblemDetail`).

### Q2: Why keep Flyway with `ddl-auto=validate` and domain exceptions instead of `ResponseStatusException` in services?
**Answer:**
- Flyway gives versioned, auditable DDL changes (`V1`–`V4`), while `spring.jpa.hibernate.ddl-auto=validate` guarantees at startup that JPA entity mappings (`@Column`, lengths, `uniqueConstraints`, FK nullability) match the actual MySQL schema without Hibernate mutating tables unexpectedly.
- Throwing domain exceptions (`ResourceNotFoundException`, `DuplicateResourceException`, `BusinessConflictException`) keeps `@Service` classes decoupled from HTTP/web types and lets `GlobalExceptionHandler` consistently format every error as RFC 7807 `ProblemDetail`.
