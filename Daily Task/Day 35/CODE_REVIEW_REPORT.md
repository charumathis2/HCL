# Peer Code Review Report — Day 34 (`books-api`)

- **Reviewer:** Peer Review (Day 35 Daily Hands-on Task)
- **Repository / Folder Reviewed:** [`Daily Task/Day 34`](../Day%2034/) (`com.hcl:books-api:1.0.0`)
- **Stack:** Java 21, Spring Boot 3.5.6, Spring Data JPA, MySQL, Flyway, Springdoc OpenAPI 2.8.9
- **Reference Standards:** Module 5 & Module 6 Spring Boot criteria (inferred Concept Mandate rows 5–6)
- **Review Mode:** Review documented **and all 16 comments resolved** in [`Daily Task/Day 35`](./) (baseline `Day 34` kept intact)

---

## Strengths Observed

1. **Clean layered architecture & constructor injection** — Every controller and service uses `private final` fields with constructor injection (`BookController`, `PublisherController`, `BookService`, `PublisherService`).
2. **DTO separation with Java `record`s** — No JPA entity is exposed from any controller endpoint.
3. **Strong `Publisher` reference implementation** — `PublisherController` sets the `Location` header on `201 Created`, allowlists `sortBy`/`direction`, returns typed `Page<PublisherResponse>`, and `PublisherService` marks read queries `@Transactional(readOnly = true)` and checks duplicate emails on both create and update.
4. **Custom Bean Validation** — `@ValidIsbn` + `IsbnValidator` properly implements the ISBN-13 checksum algorithm.
5. **Flyway + `ddl-auto=validate`** — Clean sequential migrations (`V1`, `V2`, `V3`) and optimistic locking via `@Version` on `Book`.
6. **RFC 7807 `ProblemDetail` adoption** — Centralized `@RestControllerAdvice` already structures errors with `ProblemDetail`.
7. **N+1 awareness already started** — `BookRepository.findAll(Pageable)`, `findByIdWithAuthor`, and `searchBooks` already use `@EntityGraph` / `JOIN FETCH`.

---

## Detailed Findings

### Critical

#### [CR-01] Hardcoded database password committed to Git
- **Layer:** Configuration / Security
- **File:** `Day 34/src/main/resources/application.properties` (line 8)
- **Issue:** `spring.datasource.password` is stored in plaintext in version control (value intentionally redacted from this report).
- **Impact:** Credential exposure in Git history and inability to deploy safely across environments.
- **Recommended Fix:** Externalize via environment variables and rotate the credential if the repo is shared:
  ```properties
  spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/books_db}
  spring.datasource.username=${DB_USERNAME:root}
  spring.datasource.password=${DB_PASSWORD}
  ```

---

### High

#### [CR-02] Missing `@NotNull` on `BookRequest.totalCopies` causes `NullPointerException` (HTTP 500)
- **Layer:** DTO / Validation
- **File:** `Day 34/src/main/java/com/hcl/booksapi/dto/BookRequest.java` (lines 27–29)
- **Issue:** `@Positive` allows `null`. When `totalCopies` is omitted from JSON, validation passes and unboxing `Integer` → `int` in `Book` constructor / `setTotalCopies` throws `NullPointerException` (500).
- **Recommended Fix:** Add `@NotNull(message = "Total copies is required")` above `@Positive`.

#### [CR-03] `BookService.borrowBook()` throws raw `RuntimeException` and keeps demo rollback trigger
- **Layer:** Service / Exception Handling / Transactions
- **File:** `Day 34/src/main/java/com/hcl/booksapi/service/BookService.java` (lines 120–135)
- **Issue:** Missing book and no-copies-available throw generic `RuntimeException` (mapped to `500 Internal Server Error` instead of `404`/`409`). Line 132 also hardcodes `if (book.getBorrowedCopies() == 2) throw new RuntimeException("Simulated failure...")`.
- **Recommended Fix:** Throw `ResourceNotFoundException` (`404`) and a domain `BusinessConflictException` / `OutOfStockException` (`409`). Move rollback demonstration into an automated integration test rather than production code.

#### [CR-04] N+1 SELECT queries on non-paginated book queries
- **Layer:** Repository / JPA
- **Files:** `Day 34/src/main/java/com/hcl/booksapi/repository/BookRepository.java` (lines 30, 32) & `BookService.java` (lines 34–37, 104–107, 114–117)
- **Issue:** `Book.author` is `FetchType.LAZY`. `BookService.getAllBooks()` calls `bookRepository.findAll()` without an entity graph, and `findByAuthor_NameContainingIgnoreCase` / `findByAuthor_Id` lack `@EntityGraph(attributePaths = "author")`. Mapping `book.getAuthor().getName()` triggers an extra query per book.
- **Recommended Fix:** Override `findAll()` (or call a dedicated method) and annotate `findByAuthor_NameContainingIgnoreCase` and `findByAuthor_Id` with `@EntityGraph(attributePaths = "author")`.

#### [CR-05] `GlobalExceptionHandler` misses DB conflict / optimistic lock handlers and drops error logs
- **Layer:** Exception Handling
- **File:** `Day 34/src/main/java/com/hcl/booksapi/exception/GlobalExceptionHandler.java` (lines 21–25, 48–56, 79–87)
- **Issues:**
  1. `DataIntegrityViolationException` (e.g., duplicate ISBN or FK violation) and `ObjectOptimisticLockingFailureException` (from `@Version` on `Book`) fall through to generic `500`.
  2. `handleGeneralException` swallows the exception without logging it via SLF4J.
  3. `handleNotFound` omits `problem.setTitle("Not Found")`.
  4. `handleResponseStatusException` hardcodes title `"Request Failed"` for every status code.
- **Recommended Fix:** Add `409 Conflict` handlers for integrity and optimistic-locking failures, add `private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);` and call `log.error("Unhandled exception", exception);`, and set accurate titles per status.

#### [CR-06] Missing automated tests and `spring-boot-starter-test`
- **Layer:** Testing / Build
- **File:** `Day 34/pom.xml` (no test dependency; no `src/test` directory)
- **Issue:** Zero unit, controller, or JPA slice tests exist (`Day 34/README.md` also notes remaining endpoint tests were skipped).
- **Recommended Fix:** Add `spring-boot-starter-test` (`<scope>test</scope>`) and cover `BookService`, `PublisherService`, `BookController` (`@WebMvcTest`), `PublisherController`, and `IsbnValidator`.

---

### Medium

#### [CR-07] Unsupported XML media type advertised in `BookController`
- **Layer:** Controller / Build
- **Files:** `Day 34/src/main/java/com/hcl/booksapi/controller/BookController.java` (lines 58–60, 82–85, 117, 148, 181, 231–234, 259–262) & `pom.xml`
- **Issue:** Endpoints declare `produces = MediaType.APPLICATION_XML_VALUE`, but `jackson-dataformat-xml` is not in `pom.xml`. Clients sending `Accept: application/xml` will fail.
- **Recommended Fix:** Either add `com.fasterxml.jackson.dataformat:jackson-dataformat-xml` or remove `APPLICATION_XML_VALUE`.

#### [CR-08] Web-layer `ResponseStatusException` leaked into `PublisherService` and null-returns in `BookService`
- **Layer:** Service / Architecture
- **Files:** `Day 34/src/main/java/com/hcl/booksapi/service/PublisherService.java` (lines 13, 16, 53, 72) & `BookService.java` (lines 53–56, 67–97)
- **Issue:** `PublisherService` imports Spring Web's `ResponseStatusException` to signal duplicate email (`409`). Conversely, `BookService` returns `null`/`boolean`, forcing `BookController` to perform status mapping.
- **Recommended Fix:** Introduce a domain `DuplicateResourceException` (mapped to `409` in `GlobalExceptionHandler`) and have `BookService` throw `ResourceNotFoundException` consistently like `PublisherService`.

#### [CR-09] `BookController.getPaginatedBooks()` uses `ResponseEntity<?>` and skips `sortBy`/`direction` validation
- **Layer:** Controller / Security / OpenAPI
- **File:** `Day 34/src/main/java/com/hcl/booksapi/controller/BookController.java` (lines 278–292)
- **Issue:** Wildcard return type degrades OpenAPI schema docs and type safety. Unvalidated `sortBy` allows invalid entity property names to throw `PropertyReferenceException` (`500`).
- **Recommended Fix:** Return `ResponseEntity<Page<BookResponse>>` and validate `sortBy` against an allowlist (`id`, `title`, `category`, `totalCopies`) plus `direction` (`asc`/`desc`), matching `PublisherController`.

#### [CR-10] Missing `Location` header on `POST /api/v1/books` and non-JSON return on `/borrow`
- **Layer:** Controller / REST Design
- **File:** `Day 34/src/main/java/com/hcl/booksapi/controller/BookController.java` (lines 116–128, 294–300)
- **Issue:** `createBook` returns `201` without a `Location` header (inconsistent with `PublisherController.createPublisher`), and `borrowBook` returns plain text `"Book borrowed successfully"`.
- **Recommended Fix:** Build the URI via `ServletUriComponentsBuilder` on `createBook`, and return a structured JSON DTO (e.g., `BookResponse` or borrow status record) on `/borrow`.

#### [CR-11] `searchBooks` OpenAPI docs promise author search, but JPQL omits `author.name`
- **Layer:** Repository / OpenAPI
- **Files:** `Day 34/src/main/java/com/hcl/booksapi/controller/BookController.java` (lines 226–227) & `BookRepository.java` (lines 22–28)
- **Issue:** Swagger says *"Searches books by title, author or category using JPQL"*, while JPQL only filters `b.title` and `b.category`.
- **Recommended Fix:** Add `OR LOWER(b.author.name) LIKE LOWER(CONCAT('%', :keyword, '%'))` to `searchBooks`.

#### [CR-12] `BookService.updateBook()` ignores `isbn`, `createBook()` lacks duplicate ISBN check, `patchBook()` skips copy invariant
- **Layer:** Service / Business Rules
- **File:** `Day 34/src/main/java/com/hcl/booksapi/service/BookService.java` (lines 58–91)
- **Issues:**
  - `createBook` doesn't check `existsByIsbn`, so duplicates hit the DB constraint (`500`).
  - `updateBook` requires a valid `isbn` in `BookRequest` yet never updates `book.setIsbn(...)`.
  - `patchBook` lets `totalCopies` be lowered below `borrowedCopies`.
  - Class-level `@Transactional` leaves `getAllBooks`, `getBookById`, `searchBooks`, `searchBooksByAuthorName`, `getBooksByAuthor` as read-write instead of `@Transactional(readOnly = true)`.
- **Recommended Fix:** Add `existsByIsbn`/`existsByIsbnAndIdNot` checks, update `isbn` (or make update DTO omit it if immutable), enforce `totalCopies >= borrowedCopies`, and annotate read methods with `@Transactional(readOnly = true)`.

#### [CR-13] Missing `@Size` bounds on request DTOs & incomplete `@Column` metadata on `Book`/`Author`
- **Layer:** DTO / Entity
- **Files:** `BookRequest.java` (line 24), `PublisherRequest.java` (lines 8–16), `Author.java` (lines 15–18), `Book.java` (lines 13–25)
- **Issues:**
  - `PublisherRequest` has no `@Size(max = 100/150)` and `BookRequest.category` has no `@Size(max = 100)` — oversized strings fail at MySQL insert time instead of returning `400`.
  - `Book` omits `@Column(nullable = false, length = ...)` and `unique = true` on `isbn`; `@JoinColumn` lacks `nullable = false`.
  - `Author.books` uses `CascadeType.ALL`, meaning deleting an author silently deletes all their books.
- **Recommended Fix:** Mirror DB lengths/nullability in DTOs and entities, and restrict `Author.books` cascade unless cascading deletion is intentional.

---

### Low

#### [CR-14] `PublisherController`, Publisher DTOs, and `OpenApiConfig` missing OpenAPI documentation
- **Layer:** Documentation / OpenAPI
- **Files:** `PublisherController.java`, `PublisherRequest.java`, `PublisherResponse.java`, `OpenApiConfig.java` (lines 18–22)
- **Issue:** Unlike `BookController`, the Publisher API has no `@Tag`, `@Operation`, `@ApiResponses`, or `@Schema` annotations, and `OpenApiConfig` only describes books and authors.
- **Recommended Fix:** Mirror `BookController`'s OpenAPI annotations and mention publishers in `OpenApiConfig`.

#### [CR-15] Redundant index on `publishers.email` in Flyway V3 & `Publisher` entity
- **Layer:** Database / Flyway
- **Files:** `V3__create_publishers_table.sql` (lines 6, 9) & `Publisher.java` (lines 9–17)
- **Issue:** In MySQL, `UNIQUE (email)` automatically creates a unique index, making `CREATE INDEX idx_publishers_email` redundant (extra storage and write overhead).
- **Recommended Fix:** Do not edit applied `V3` in shared environments; remove redundant `@Index` in entity metadata or drop the extra index in a new `V4` migration.

#### [CR-16] Minor hygiene items (`IsbnValidator`, unused method, formatting, `open-in-view`, `GET /authors/{id}/books`)
- **Files & Lines:**
  - `IsbnValidator.java` (line 12): Returning `true` for `null` follows Bean Validation convention so optional fields can reuse `@ValidIsbn`.
  - `BookService.java` (lines 109–112): `getAuthorName()` is unused dead code.
  - `BookController.java` (line 276): extra leading indentation before `@Operation`.
  - `BookController.java` (lines 269–272): returns `404` when an author exists with 0 books instead of checking author existence first and returning `200 []`.
  - `application.properties` (line 12): disable `spring.jpa.show-sql=true` outside local dev and consider `spring.jpa.open-in-view=false`.

---

## Review Comment Tracker (PR Deliverable Format)

| ID | Severity | Layer | File | Status |
|---|---|---|---|---|
| CR-01 | Critical | Config / Security | `application.properties:8` | **Resolved** (env vars + `show-sql=false`, `open-in-view=false`) |
| CR-02 | High | DTO / Validation | `BookRequest.java:24-30` | **Resolved** (`@NotNull` + `@Size(max=100)`) |
| CR-03 | High | Service | `BookService.java:144-161` | **Resolved** (`BusinessConflictException`, demo failure removed) |
| CR-04 | High | Repository / JPA | `BookRepository.java:16-40` | **Resolved** (`@EntityGraph(attributePaths = "author")`) |
| CR-05 | High | Exception Handling | `GlobalExceptionHandler.java` | **Resolved** (409 handlers, titles, SLF4J logging) |
| CR-06 | High | Testing / Build | `pom.xml`, `src/test/` | **Resolved** (22 tests passing via `mvn test`) |
| CR-07 | Medium | Controller / Build | `BookController.java`, `pom.xml` | **Resolved** (`jackson-dataformat-xml` added & tested) |
| CR-08 | Medium | Service / Architecture | `PublisherService.java`, `BookService.java` | **Resolved** (`DuplicateResourceException`, `ResourceNotFoundException`) |
| CR-09 | Medium | Controller | `BookController.java:222-236` | **Resolved** (`ResponseEntity<Page<BookResponse>>` + allowlist) |
| CR-10 | Medium | Controller / REST | `BookController.java:111-116,246-250` | **Resolved** (`Location` header + `BorrowBookResponse`) |
| CR-11 | Medium | Repository / OpenAPI | `BookRepository.java:27-34` | **Resolved** (`LOWER(b.author.name)` added to JPQL) |
| CR-12 | Medium | Service | `BookService.java` | **Resolved** (ISBN checks/update, copy invariant, `readOnly = true`) |
| CR-13 | Medium | DTO / Entity | `BookRequest`, `PublisherRequest`, `Book`, `Author` | **Resolved** (`@Size`, `@Column`, restricted cascade) |
| CR-14 | Low | OpenAPI | `PublisherController`, `Publisher*`, `OpenApiConfig` | **Resolved** (full OpenAPI annotations added) |
| CR-15 | Low | Database / Flyway | `V4__drop_redundant_publishers_email_index.sql`, `Publisher.java` | **Resolved** (redundant `@Index` removed + `V4` added) |
| CR-16 | Low | Hygiene / REST | `IsbnValidator`, `BookService`, `BookController` | **Resolved** (null convention, dead code removed, `404` vs `200 []`) |

> Verified with `mvn test`: **22 tests run, 0 failures, 0 errors, 0 skipped** (`BUILD SUCCESS`).
