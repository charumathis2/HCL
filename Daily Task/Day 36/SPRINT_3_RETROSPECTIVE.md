# Sprint 3 Retrospective — Module 6 Checkpoint

- **Sprint:** 3 (Week 6, Module 6)
- **Topic:** Consolidation of Module 6 (`books-api`)
- **Format:** What Went Well / What To Improve / Follow-up Notes *(backlog updates & Sprint 4 planning intentionally excluded as Project Task)*

---

## What Went Well
1. **Clean layered architecture across both modules:** Consistent Controller → Service → Repository → Entity separation with constructor injection and immutable Java `record` DTOs.
2. **Reliable schema evolution with Flyway:** Migrations `V1`–`V4` applied cleanly on MySQL 8.0 and passed Hibernate `ddl-auto=validate`, catching mapping mismatches early.
3. **High-value peer code review (Day 35):** Reviewing Day 34 surfaced real gaps (hardcoded DB credential, missing `@NotNull` on `totalCopies`, N+1 queries, missing XML converter, unvalidated `sortBy`, missing tests), and resolving them raised checklist compliance from `6/18` to `17/18` PASS.
4. **Automated tests & live Swagger confidence:** Added `22` unit & `@WebMvcTest` slice tests that run in seconds without needing MySQL, plus `24/24` live Swagger/API smoke checks against `localhost:8080`.
5. **Consistent RFC 7807 error handling:** Every error response (`400`, `404`, `409`, `500`) now returns structured `ProblemDetail` JSON with clear titles and server-side SLF4J logging for unexpected failures.

---

## What To Improve
1. **Add tests alongside features (not at sprint end):** Day 34 initially shipped with no `src/test` suite; writing `@WebMvcTest` and Mockito unit tests during feature implementation prevents regression surprises like the missing `jackson-dataformat-xml` converter or `totalCopies` NPE.
2. **Never commit credentials even in local practice repos:** Use `${DB_PASSWORD}` environment variables from Day 1 of any new service template so secrets never enter Git history.
3. **Keep OpenAPI specs in sync automatically:** Remember to re-export `openapi.json` whenever a controller or DTO changes (earlier `PublisherController` lacked Swagger annotations until Day 35).
4. **Avoid leaving demo failure triggers in production services:** Keep rollback simulations inside dedicated tests rather than conditional `throw new RuntimeException(...)` branches inside `BookService`.
5. **Consolidate collection endpoints earlier:** Instead of keeping both unbounded `GET /api/v1/books` and `GET /api/v1/books/page`, prefer a single paginated collection endpoint from the start (matching `GET /api/v1/publishers`).

---

## Key Takeaways for Next Code Reviews & Demos
- Always verify `application.properties` has zero plaintext secrets before committing.
- Check every `@Positive` / `@Min` wrapper field (`Integer`, `Long`) for `@NotNull`.
- Double-check `produces`/`consumes` media types against `pom.xml` dependencies.
- Run both `mvn test` and a quick Swagger smoke-test sweep (`201`, `400`, `404`, `409`, `204`) before demo day.
