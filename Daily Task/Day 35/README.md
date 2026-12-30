# Day 35 – Pair Code Review & Fixes (Books API Service)

## Task Metadata

| Field | Value |
|---|---|
| **Week** | 6 |
| **Sprint** | 3 |
| **Module(s)** | 6 |
| **Topic** | Project Build Day — Service 1 |
| **TOC Sub-topics Covered** | Consolidation of Module 6 |
| **Key Concepts (session)** | Code review guidelines for Spring Boot layers |
| **Daily Hands-on Task** | Pair code review: swap repos with a partner and review each other's service against the Concept Mandate rows 5–6. |
| **Deliverable** | Code review report + updated `books-api` service with review comments resolved |
| **Git Commit** | `day-35: project-build-day` |
| **Done When** | Service 1 meets Concept Mandate rows 5–6 |

> **Scope Note:** This folder covers **only the Daily Hands-on Task** column (reviewing the service and resolving the review comments on `books-api`). The Project Task column (`Project Build Day — Service 1` own project) is intentionally excluded.
>
> **Review Target:** Copied from [`Daily Task/Day 34`](../Day%2034/) (`books-api`, Spring Boot 3.5.6 / Java 21) so `Day 34` remains intact while `Day 35` holds the reviewed and fixed `src/main` + `src/test` codebase, matching the structure of Days 31–34.

---

## Contents

| Path | Purpose |
|---|---|
| `src/main/` | Reviewed & improved Spring Boot `books-api` source code (all 16 review findings resolved + Flyway `V4`) |
| `src/test/` | Automated unit tests & `@WebMvcTest` controller slice tests (`22` tests passing) |
| `pom.xml` | Maven config updated with `jackson-dataformat-xml` and `spring-boot-starter-test` |
| `openapi.json` | Carried forward from Day 34 (live OpenAPI spec served at `/v3/api-docs` with updated Publisher docs) |
| [`CODE_REVIEW_GUIDELINES.md`](./CODE_REVIEW_GUIDELINES.md) | Reusable layer-by-layer code review checklist for Spring Boot services |
| [`CONCEPT_MANDATE_CHECKLIST.md`](./CONCEPT_MANDATE_CHECKLIST.md) | Before (`Day 34`) vs After (`Day 35`) evaluation against Module 5–6 criteria |
| [`CODE_REVIEW_REPORT.md`](./CODE_REVIEW_REPORT.md) | All 16 findings (**CR-01** to **CR-16**), exact fixes applied, and resolved comment tracker |

---

## Review Summary (Day 34 → Day 35)

| Metric | Day 34 (Before) | Day 35 (After) |
|---|---|---|
| Total Criteria Evaluated (Modules 5 & 6) | 18 | 18 |
| **PASS** | 6 | 17 |
| **PARTIAL** | 7 | 1 *(pagination sub-path kept for backward compatibility)* |
| **FAIL** | 5 | 0 |
| Review Findings Logged | 16 (1 Critical, 5 High, 7 Medium, 3 Low) | 16 / 16 **Resolved** |

---

## Verification

- Command: `mvn test`
- Compiler: 24 main source files, 5 test source files compiled cleanly (Java 21 release target).
- Tests: **22 run, 0 failures, 0 errors, 0 skipped** (`BookControllerTest`, `PublisherControllerTest`, `BookServiceTest`, `PublisherServiceTest`, `IsbnValidatorTest`).
- Result: **BUILD SUCCESS**

### Running Locally
Set environment variables instead of hardcoding secrets:
```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/books_db"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="<your-mysql-password>"
mvn spring-boot:run
```
