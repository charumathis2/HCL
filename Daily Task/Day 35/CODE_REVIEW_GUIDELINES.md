# Code Review Guidelines — Spring Boot Layers

Reusable checklist for peer-reviewing layered Spring Boot REST microservices (Controller → Service → Repository → Entity / DB, plus cross-cutting DTO, Validation, Exception Handling, OpenAPI, Config, and Testing).

---

## 1. Controller Layer (`@RestController`)
- [ ] Uses plural, noun-based versioned URIs (e.g., `/api/v1/books`, `/api/v1/publishers`).
- [ ] Thin controllers: no business logic, no direct repository calls, no manual entity mapping.
- [ ] Returns typed DTOs (`ResponseEntity<T>`), never JPA entities and never raw wildcards (`ResponseEntity<?>`).
- [ ] Uses accurate HTTP status codes: `200 OK`, `201 Created` (with `Location` header), `204 No Content`, `400`, `404`, `409`.
- [ ] Validates pagination (`page >= 0`, bounded `size`), `sortBy` allowlist, and `direction` (`asc`/`desc`).
- [ ] Declares only `produces`/`consumes` media types actually supported by classpath converters.
- [ ] Uses `@Valid` on `@RequestBody` payloads.
- [ ] Uses constructor injection only (no field `@Autowired`).
- [ ] Consistent OpenAPI annotations (`@Tag`, `@Operation`, `@ApiResponses`, `@Parameter`) across all controllers.

## 2. DTO Layer
- [ ] Separate request and response DTOs (Java `record`s preferred for immutability).
- [ ] Create/Update/Patch DTOs reflect required vs optional semantics accurately.
- [ ] Never leaks internal columns (passwords, audit secrets, internal optimistic lock fields unless intended).
- [ ] OpenAPI `@Schema` descriptions and realistic examples provided consistently.

## 3. Validation Layer
- [ ] Every nullable wrapper (`Integer`, `Long`, etc.) that must be present carries `@NotNull` (since `@Positive`/`@Min` ignore `null`).
- [ ] String fields enforce `@NotBlank` (where required) and `@Size(max = ...)` matching database column lengths.
- [ ] Format validators (`@Email`, custom `@Constraint`) are reusable and follow Bean Validation convention (return `true` for `null` so nullability stays controlled by `@NotNull`/`@NotBlank`).

## 4. Service Layer (`@Service`)
- [ ] Contains all business rules, orchestration, duplicate checks, and entity ↔ DTO mapping.
- [ ] Does **not** depend on HTTP/web classes (e.g., avoid throwing `ResponseStatusException` in services; throw domain exceptions instead).
- [ ] Uses constructor injection.
- [ ] Marks read-only queries with `@Transactional(readOnly = true)` and mutating methods with `@Transactional`.
- [ ] No dead/unused public methods and no hardcoded demo/test failure triggers left in main code.
- [ ] Update (`PUT`) updates all mutable fields defined on the request DTO (or documents immutable fields explicitly).
- [ ] Partial update (`PATCH`) validates cross-field invariants (e.g., `totalCopies >= borrowedCopies`).
- [ ] No `null` returns for missing records when callers expect `404` — throw a domain `ResourceNotFoundException`.

## 5. Repository Layer (`@Repository` / `JpaRepository`)
- [ ] Uses derived queries or parameterized JPQL (`:param`) — never string concatenation.
- [ ] JPQL queries match the documented API search criteria.
- [ ] Prevents **N+1 queries** on `LAZY` associations with `@EntityGraph` or `JOIN FETCH` for list/search endpoints.
- [ ] Provides existence checks (`existsBy...`, `existsBy...AndIdNot`) for uniqueness rules.

## 6. Entity & Relationship Layer (`@Entity`)
- [ ] Explicit `@Table(name = ...)` and `@Column(nullable = ..., length = ...)` matching Flyway DDL constraints.
- [ ] `@ManyToOne` uses `fetch = FetchType.LAZY` and explicit `@JoinColumn(name = ..., nullable = ...)`.
- [ ] Avoids blanket `CascadeType.ALL` on parent-to-child collections unless delete propagation is truly desired.
- [ ] Avoids redundant `@Index` declarations on columns already covered by a MySQL `UNIQUE` constraint.
- [ ] Uses `@Version` for optimistic locking on concurrently updated rows.

## 7. Database & Flyway Migrations
- [ ] `spring.jpa.hibernate.ddl-auto=validate` (never `update` / `create-drop` outside scratch tests).
- [ ] Sequential, immutable, descriptive Flyway migrations (`V1__...`, `V2__...`, `V3__...`).
- [ ] Proper `NOT NULL`, `UNIQUE`, `FOREIGN KEY`, and `DEFAULT` constraints defined in SQL.
- [ ] No duplicate indexes on the same column.

## 8. Exception Handling (`@RestControllerAdvice`)
- [ ] Returns standardized RFC 7807 `ProblemDetail` payloads with consistent `title`, `status`, and `detail`.
- [ ] Handles: `ResourceNotFoundException` (`404`), `DuplicateResourceException` (`409`), `MethodArgumentNotValidException` (`400` with field errors), `HttpMessageNotReadableException` (`400`), `MethodArgumentTypeMismatchException` (`400`), `DataIntegrityViolationException` (`409`), and `ObjectOptimisticLockingFailureException` (`409`).
- [ ] Catch-all `Exception` handler returns a safe generic message **and** logs the stack trace via SLF4J.

## 9. Configuration, Security & Observability
- [ ] **No hardcoded passwords or secrets** in `application.properties` / `application.yaml` (use `${ENV_VAR}` placeholders).
- [ ] Disable `spring.jpa.show-sql=true` outside local debugging; prefer structured logging levels.
- [ ] Consider `spring.jpa.open-in-view=false` so accidental lazy fetches fail fast during review/testing.

## 10. Testing & Verification
- [ ] `spring-boot-starter-test` declared in `pom.xml`.
- [ ] Unit tests for service logic (Mockito), controller slice tests (`@WebMvcTest`), and repository tests (`@DataJpaTest`).
- [ ] Negative/edge-case coverage: invalid payloads, duplicate constraints, missing IDs, optimistic lock / rollback paths.
