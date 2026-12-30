# Concept Mandate Rows 5–6 Checklist — Day 34 (Before) → Day 35 (After)

> **Note:** The exact Concept Mandate spreadsheet was not attached. The table maps standard **Module 5 (REST, DTOs, Validation, Exception Handling, OpenAPI)** and **Module 6 (Spring Data JPA, Relationships, Migrations, Pagination, `@Transactional`)** criteria across the baseline [`Day 34`](../Day%2034/) code and the updated [`Day 35`](./src/) code.

---

## Row 5 — RESTful APIs, DTOs, Validation, Exception Handling & OpenAPI

| # | Criterion | Day 34 | Day 35 | What Changed in Day 35 |
|---|---|---|---|---|
| 5.1 | Versioned, noun-based REST endpoints & HTTP verbs | PARTIAL | **PARTIAL** | `POST /books/{id}/borrow` now returns typed JSON `BorrowBookResponse`. Kept `/books/page` sub-path for backward compatibility with Day 34 callers. |
| 5.2 | Accurate HTTP status codes & `Location` header on `201` | PARTIAL | **PASS** | Added `Location` header on `POST /api/v1/books` via `ServletUriComponentsBuilder`. `GET /authors/{id}/books` now returns `200 []` for an existing author with 0 books and `404` when the author is missing. |
| 5.3 | Typed Request/Response DTOs (entities never exposed) | PASS | **PASS** | Replaced `ResponseEntity<?>` in `BookController.getPaginatedBooks` with `ResponseEntity<Page<BookResponse>>` and added `BorrowBookResponse`. |
| 5.4 | Content negotiation matches classpath converters | FAIL | **PASS** | Added `jackson-dataformat-xml` in `pom.xml`; verified with `BookControllerTest#getAllBooksSupportsXmlContentNegotiation`. |
| 5.5 | Jakarta Bean Validation (`@Valid`, constraints, custom validator) | PARTIAL | **PASS** | Added `@NotNull` on `BookRequest.totalCopies`, `@Size(max=100/150)` matching DB column lengths on `BookRequest.category` and `PublisherRequest`, and updated `IsbnValidator` to return `true` on `null`. |
| 5.6 | Centralized `@RestControllerAdvice` with RFC 7807 `ProblemDetail` | PARTIAL | **PASS** | Added `DuplicateResourceException`, `BusinessConflictException`, `DataIntegrityViolationException`, and `ObjectOptimisticLockingFailureException` (`409 Conflict`), consistent titles, and SLF4J logging in `handleGeneralException`. |
| 5.7 | Consistent domain exceptions decoupled from web layer | FAIL | **PASS** | Removed `ResponseStatusException` from `PublisherService`; removed `null`/`boolean` returns and raw `RuntimeException` from `BookService`. |
| 5.8 | OpenAPI / Swagger documentation complete | PARTIAL | **PASS** | Added full `@Tag`/`@Operation`/`@ApiResponses`/`@Parameter` on `PublisherController`, `@Schema` on Publisher DTOs & `BorrowBookResponse`, and updated `OpenApiConfig`. `searchBooks` JPQL now matches the author-search description. |

---

## Row 6 — Spring Data JPA, Relationships, Flyway Migrations, Pagination & Transactions

| # | Criterion | Day 34 | Day 35 | What Changed in Day 35 |
|---|---|---|---|---|
| 6.1 | Entity mappings aligned with schema (`@Column`, lengths, constraints) | PARTIAL | **PASS** | Aligned `@Column(nullable = false, length = ...)`, `uniqueConstraints`, and `@JoinColumn(nullable = false)` across `Author`, `Book`, and `Publisher`. |
| 6.2 | JPA relationships & fetch strategy (`LAZY`, safe cascades) | PARTIAL | **PASS** | Restricted `Author.books` from `CascadeType.ALL` to `{CascadeType.PERSIST, CascadeType.MERGE}` and set `optional = false` on `Book.author`. |
| 6.3 | N+1 query prevention (`@EntityGraph` / `JOIN FETCH`) | FAIL | **PASS** | Added `@EntityGraph(attributePaths = "author")` on `BookRepository.findAll()`, `findByAuthor_NameContainingIgnoreCase`, and `findByAuthor_Id`. |
| 6.4 | Derived queries & parameterized JPQL correctness | PASS | **PASS** | Added `OR LOWER(b.author.name) LIKE ...` to `searchBooks` JPQL plus `existsByIsbn` and `existsByIsbnAndIdNot`. |
| 6.5 | Flyway migrations with `ddl-auto=validate` | PASS | **PASS** | Kept `V1`–`V3` immutable and added `V4__drop_redundant_publishers_email_index.sql` to drop the duplicate MySQL index. |
| 6.6 | Pagination & sorting with parameter validation | PASS | **PASS** | Added `SORTABLE_FIELDS` allowlist and `direction` validation to `BookController.getPaginatedBooks`, matching `PublisherController`. |
| 6.7 | `@Transactional` boundaries & optimistic locking (`@Version`) | PASS | **PASS** | Added `@Transactional(readOnly = true)` to all read methods in `BookService` and removed demo failure trigger in `borrowBook`. |
| 6.8 | Constructor injection across layers | PASS | **PASS** | Maintained `private final` constructor injection everywhere. |
| 6.9 | Secure configuration (no committed credentials) | FAIL | **PASS** | Externalized `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in `application.properties`, set `show-sql=false`, and added `open-in-view=false`. |
| 6.10 | Automated tests & verification | FAIL | **PASS** | Added `spring-boot-starter-test` and 5 test classes (22 tests passing via `mvn test`). |

---

## Summary Score

| Stage | PASS | PARTIAL | FAIL | Total |
|---|---|---|---|---|
| **Day 34 (Before Review Fixes)** | 6 | 7 | 5 | 18 |
| **Day 35 (After Review Fixes)** | **17** | **1** | **0** | **18** |
