# Concept Mandate Rows 5–6 Checklist — Day 34 (`books-api`)

> **Note:** The exact Concept Mandate spreadsheet was not provided. The table below maps **Row 5 (Module 5: REST API Design, Validation, Exception Handling & OpenAPI)** and **Row 6 (Module 6: Spring Data JPA, Relationships, Migrations, Pagination & `@Transactional`)** to the concrete implementation found in [`Daily Task/Day 34`](../Day%2034/).

---

## Row 5 — RESTful APIs, DTOs, Validation, Exception Handling & OpenAPI

| # | Criterion | Status | Evidence / Notes |
|---|---|---|---|
| 5.1 | Versioned, noun-based REST endpoints & HTTP verbs | **PARTIAL** | Clean `/api/v1/books` and `/api/v1/publishers` CRUD; however `/books/page` puts pagination on a sub-path alongside unbounded `GET /books`, and `POST /books/{id}/borrow` returns a raw `String`. |
| 5.2 | Accurate HTTP status codes & `Location` header on `201` | **PARTIAL** | `PublisherController.createPublisher` sets `Location` header (`201`). `BookController.createBook` omits `Location`. `GET /authors/{id}/books` returns `404` for both missing author and author with 0 books. |
| 5.3 | Typed Request/Response DTOs (entities never exposed) | **PASS** | Uses Java `record` DTOs (`BookRequest`, `BookPatchRequest`, `BookResponse`, `PublisherRequest`, `PublisherResponse`). Only flaw: `BookController.getPaginatedBooks` uses wildcard `ResponseEntity<?>`. |
| 5.4 | Content negotiation matches classpath converters | **FAIL** | `BookController` declares `MediaType.APPLICATION_XML_VALUE`, but `pom.xml` has no `jackson-dataformat-xml` dependency. |
| 5.5 | Jakarta Bean Validation (`@Valid`, constraints, custom validator) | **PARTIAL** | Strong custom `@ValidIsbn` / `IsbnValidator`. Missing `@NotNull` on `BookRequest.totalCopies`, missing `@Size(max=...)` on `BookRequest.category` and all `PublisherRequest` fields. `IsbnValidator` returns `false` on `null`. |
| 5.6 | Centralized `@RestControllerAdvice` with RFC 7807 `ProblemDetail` | **PARTIAL** | Handles `ResourceNotFoundException`, validation, JSON parse, type mismatch, `ResponseStatusException`, and fallback `Exception`. Missing `DataIntegrityViolationException`, `ObjectOptimisticLockingFailureException`, title on `404`, and logging in fallback handler. |
| 5.7 | Consistent domain exceptions decoupled from web layer | **FAIL** | `PublisherService` throws `ResponseStatusException` (web class inside service). `BookService` returns `null`/`boolean` or raw `RuntimeException` (`borrowBook`). |
| 5.8 | OpenAPI / Swagger documentation complete | **PARTIAL** | `BookController` and Book DTOs are well-annotated; `PublisherController`, `PublisherRequest`, `PublisherResponse`, and `OpenApiConfig` description omit the Publisher API. `BookController.searchBooks` docs claim author search, which JPQL doesn't do. |

---

## Row 6 — Spring Data JPA, Relationships, Flyway Migrations, Pagination & Transactions

| # | Criterion | Status | Evidence / Notes |
|---|---|---|---|
| 6.1 | Entity mappings aligned with schema (`@Column`, lengths, constraints) | **PARTIAL** | `Publisher` matches `V3` well. `Author` lacks `length = 100` & `unique = true`. `Book` lacks `nullable = false`, `length`, `unique = true` on `isbn`, and `nullable = false` on `author_id`. |
| 6.2 | JPA relationships & fetch strategy (`LAZY`, safe cascades) | **PARTIAL** | `Book.author` correctly uses `FetchType.LAZY`. `Author.books` uses `CascadeType.ALL` without explicit delete-protection check. |
| 6.3 | N+1 query prevention (`@EntityGraph` / `JOIN FETCH`) | **FAIL** | `findAll(Pageable)`, `findByIdWithAuthor`, and `searchBooks` fetch `author` properly, but `getAllBooks()` (`findAll()`), `findByAuthor_NameContainingIgnoreCase`, and `findByAuthor_Id` trigger N+1 queries. |
| 6.4 | Derived queries & parameterized JPQL correctness | **PASS** | Uses safe derived queries and parameterized `:keyword` JPQL. (Note: `searchBooks` JPQL omits `b.author.name`, flagged as doc/spec mismatch under 5.8.) |
| 6.5 | Flyway migrations with `ddl-auto=validate` | **PASS** | `V1`, `V2`, `V3` run sequentially with `spring.jpa.hibernate.ddl-auto=validate`. (Minor optimization: drop redundant `idx_publishers_email` in `V3`.) |
| 6.6 | Pagination & sorting with parameter validation | **PASS** | `PublisherController` validates `page`, `size` (1–100), `sortBy` allowlist, and `direction`. (`BookController.getPaginatedBooks` still needs `sortBy`/`direction` validation.) |
| 6.7 | `@Transactional` boundaries & optimistic locking (`@Version`) | **PASS** | Class-level `@Transactional` on services, `@Transactional(readOnly = true)` on `PublisherService` reads and `BookService.getBooks`, and `@Version` on `Book`. (Remaining reads in `BookService` should add `readOnly = true`.) |
| 6.8 | Constructor injection across layers | **PASS** | All controllers and services use `private final` fields with constructor injection. |
| 6.9 | Secure configuration (no committed credentials) | **FAIL** | `application.properties:8` commits a plaintext database password to Git. |
| 6.10 | Automated tests & verification | **FAIL** | `pom.xml` has no `spring-boot-starter-test` dependency and `Day 34` has no `src/test` directory. `Day 34/README.md` notes remaining endpoint tests were skipped. |

---

## Summary Score

| Row / Scope | PASS | PARTIAL | FAIL | Total |
|---|---|---|---|---|
| **Row 5 (Module 5 — REST, DTOs, Validation, Errors, OpenAPI)** | 1 | 5 | 2 | 8 |
| **Row 6 (Module 6 — JPA, Migrations, Pagination, Transactions, Hygiene)** | 5 | 2 | 3 | 10 |
| **Total** | **6** | **7** | **5** | **18** |
