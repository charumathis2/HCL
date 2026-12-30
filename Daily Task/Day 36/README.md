# Day 36 – Sprint 3 Review — Swagger Demo

## Task Metadata

| Field | Value |
|---|---|
| **Week** | 6 |
| **Sprint** | 3 |
| **Module(s)** | 6 |
| **Topic** | Sprint 3 Review — Swagger Demo |
| **TOC Sub-topics Covered** | Checkpoint |
| **Key Concepts (session)** | Sprint review and retrospective format |
| **Daily Hands-on Task** | Each student demos their service via Swagger (5 min) and answers 2 questions; retrospective: what went well / what to improve. |
| **Deliverable** | Demo + retro notes |
| **Git Commit** | `day-36: sprint-3-review` |
| **Done When** | All endpoints demoed working |

> **Scope Note:** This folder covers **only the Daily Hands-on Task** column (5-minute Swagger demo, Q&A notes, live endpoint verification, and Sprint 3 retrospective). The Project Task column (*"Update backlog and plan Sprint 4."*) is intentionally excluded.

---

## Contents

| Path | Purpose |
|---|---|
| `src/main/`, `src/test/`, `pom.xml` | Carry-forward Spring Boot `books-api` service from Day 35 (all 16 review fixes included) |
| `openapi.json` | Fresh OpenAPI 3 specification exported live from `GET http://localhost:8080/v3/api-docs` |
| [`SWAGGER_DEMO_NOTES.md`](./SWAGGER_DEMO_NOTES.md) | 5-minute Swagger demo script, live endpoint verification table (24/24 PASS), and Q&A prep (2 questions) |
| [`SPRINT_3_RETROSPECTIVE.md`](./SPRINT_3_RETROSPECTIVE.md) | Sprint 3 retrospective: what went well, what to improve, and engineering follow-ups |

---

## Verification Summary

- **Build & Unit/Slice Tests (`mvn package`):** `22` tests run, `0` failures, `0` errors, `0` skipped (**BUILD SUCCESS**).
- **Database Migration (MySQL 8.0 `books_db`):** Flyway validated migrations `V1`–`V4` and applied `V4 - drop redundant publishers email index` cleanly (`ddl-auto=validate` passed).
- **Live Swagger & API Demo:** `24 / 24` checks **PASS** (Swagger UI, `/v3/api-docs`, Books CRUD/pagination/search/borrow/XML/errors, Publishers CRUD/pagination/errors; demo records deleted afterward).

### Running Swagger Locally
```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/books_db"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="<your-mysql-password>"
mvn spring-boot:run
```
Then open:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
