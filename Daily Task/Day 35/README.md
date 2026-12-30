# Day 35 – Pair Code Review (Books API Service)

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
| **Deliverable** | Structured code review report & checklist (review comments tracked) |
| **Git Commit** | `day-35: project-build-day` |
| **Done When** | Service 1 reviewed against Concept Mandate rows 5–6 criteria |

> **Scope Note:** This folder covers **only the Daily Hands-on Task** column. The Project Task column (`Project Build Day — Service 1` domain service implementation) is intentionally excluded.
>
> **Review Target & Criteria Note:** Because no partner repository link or Concept Mandate spreadsheet was attached, this review evaluates [`Daily Task/Day 34`](../Day%2034/) (`books-api`, Spring Boot 3.5.6 / Java 21) using standard **Module 5 & Module 6** Spring Boot criteria (REST, DTOs, Validation, Exception Handling, OpenAPI, JPA, Relationships, Flyway Migrations, Pagination/Sorting, and `@Transactional`). The Day 34 source files are left untouched; findings and proposed fixes are documented here.

---

## Contents

| File | Purpose |
|---|---|
| [`CODE_REVIEW_GUIDELINES.md`](./CODE_REVIEW_GUIDELINES.md) | Reusable layer-by-layer code review checklist for Spring Boot services |
| [`CONCEPT_MANDATE_CHECKLIST.md`](./CONCEPT_MANDATE_CHECKLIST.md) | Pass / Partial / Fail evaluation of Day 34 (`books-api`) against Module 5–6 criteria |
| [`CODE_REVIEW_REPORT.md`](./CODE_REVIEW_REPORT.md) | Detailed findings by severity & layer, exact file/line references, recommended fixes, and comment tracker |

---

## Executive Summary

| Metric | Count |
|---|---|
| Total Criteria Evaluated (Modules 5 & 6) | 18 |
| **PASS** | 6 |
| **PARTIAL** | 7 |
| **FAIL** | 5 |
| Review Findings Logged | 16 (1 Critical, 5 High, 7 Medium, 3 Low) |

### Top Action Items Before Production / Sign-off
1. **Critical:** Remove hardcoded database credentials from `application.properties` (use environment variables).
2. **High:** Add `@NotNull` on `BookRequest.totalCopies` (prevents `NullPointerException` → HTTP 500) and `@Size` bounds matching DB column lengths.
3. **High:** Stop throwing raw `RuntimeException` and remove the simulated rollback trigger in `BookService.borrowBook()`.
4. **High:** Add missing handlers in `GlobalExceptionHandler` for `DataIntegrityViolationException` and `ObjectOptimisticLockingFailureException` (plus SLF4J logging for 500 errors).
5. **High:** Fix N+1 query risk in `BookRepository` (`findAll()`, `findByAuthor_NameContainingIgnoreCase`, `findByAuthor_Id`) and add `author.name` to JPQL `searchBooks`.
6. **High:** Add automated tests (`spring-boot-starter-test` is currently missing from `pom.xml`).
