# Day 39 — AI Integration (Security): Flaw Hunt

## Task Metadata

| Field | Value |
|---|---|
| **Week** | 7 |
| **Sprint** | 4 |
| **Module(s)** | 7 |
| **Topic** | AI Integration (Security) |
| **TOC Sub-topics Covered** | Reviewing Copilot-generated security configs; identifying flaws in AI auth code |
| **Key Concepts (session)** | Typical AI security flaws: `permitAll` too broad, CSRF disabled without reason, hard-coded secrets, weak keys, no expiry, tokens in logs, missing ownership checks |
| **Daily Hands-on Task** | Flaw Hunt: review 3 AI-generated security configurations, find all flaws and fix them |
| **Deliverable** | [`FLAW_HUNT_REPORT.md`](./FLAW_HUNT_REPORT.md) |
| **Git Commit** | `day-39: ai-integration-security` |
| **Done When** | All planted flaws found (18 / 18 found, fixed, and verified with tests) |

> **Scope Note:** Covers **Daily Hands-on Task only** (no project task / `AI-USAGE.md` required).

## Folder Structure

```text
Daily Task/Day 39/
├── FLAW_HUNT_REPORT.md                 # Complete deliverable report (all 18 flaws, CWE/OWASP, fixes, checklist)
├── samples/vulnerable/                 # Original flawed AI-generated reference configs (off active classpath)
│   ├── Config1_AiWebSecurityConfig.java
│   ├── Config2_AiJwtAuth.java
│   └── Config3_AiOrderController.java
├── src/main/java/com/hcl/day39/        # Hardened, remediated Spring Boot implementations
│   ├── config/HardenedSecurityConfig.java
│   ├── security/HardenedJwtService.java
│   ├── security/HardenedJwtAuthenticationFilter.java
│   ├── security/JwtProperties.java
│   ├── security/TokenRevocationService.java
│   ├── controller/HardenedOrderController.java
│   ├── controller/WebFormController.java
│   └── exception/GlobalExceptionHandler.java
└── src/test/java/com/hcl/day39/
    └── FlawHuntSecurityVerificationTest.java
```

## Run Verification Tests

```powershell
cd "C:\Users\DELL\Documents\HCL\Daily Task\Day 39"
mvn test
```

See [`FLAW_HUNT_REPORT.md`](./FLAW_HUNT_REPORT.md) for the complete flaw table, severity breakdown, and reusable AI security review checklist.
