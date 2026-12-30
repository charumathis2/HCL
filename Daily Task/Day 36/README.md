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

> **Scope Note:** This folder covers **only the Daily Hands-on Task** column (5-minute Swagger demo notes, live verification output, OpenAPI export, and Sprint 3 retrospective). The Project Task column (*"Update backlog and plan Sprint 4."*) is intentionally excluded. Because Day 36 requires no new code changes, duplicate `src/` / `pom.xml` files were removed — the runnable `books-api` service lives in [`Daily Task/Day 35`](../Day%2035/).

---

## Contents

| File | Purpose |
|---|---|
| [`SWAGGER_DEMO_NOTES.md`](./SWAGGER_DEMO_NOTES.md) | 5-minute Swagger demo script, live endpoint verification table (24/24 PASS), and 2 Q&A answers |
| [`SPRINT_3_RETROSPECTIVE.md`](./SPRINT_3_RETROSPECTIVE.md) | Sprint 3 retrospective: what went well, what to improve, and engineering follow-ups |
| [`demo_output.txt`](./demo_output.txt) | Captured verification output (test summary, Flyway `V4` migration log, and all 24 live endpoint checks) |
| [`openapi.json`](./openapi.json) | OpenAPI 3 specification exported live from `GET http://localhost:8080/v3/api-docs` |

---

## Running the Demo Locally (from Day 35)
```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/books_db"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="<your-mysql-password>"
mvn -f "../Day 35/pom.xml" spring-boot:run
```
Then open:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
