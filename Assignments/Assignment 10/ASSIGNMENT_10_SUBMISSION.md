# Assignment 10 — SOLID and Design Patterns

> Grounded in the **SterileTrack** Hospital Sterilization Unit Cycle Compliance Tracking Portal (`server/controllers/cycleController.js` and `server/utils/acceptanceCriteria.js`).

---

## 1. Single Responsibility Principle (SRP) Violation & Refactoring

### Real-World Inspection
In the **SterileTrack** codebase (`server/controllers/cycleController.js` and `server/utils/acceptanceCriteria.js`), `createCycle` mixes multiple concerns in a single function (input validation, equipment lookup, acceptance-criteria validation, cycle persistence, notification creation, and audit logging), while `validateCycleParameters` embeds every sterilization method inside a growing `switch` statement.

To mirror the classic monolithic class anti-pattern including email sending, [`before/CycleRegistrationManager.js`](./before/CycleRegistrationManager.js) combines **three unrelated responsibilities**:

| Responsibility | Actor / Stakeholder | Reason to Change |
|---|---|---|
| **1. Validation** | CSSD Clinical Compliance / QA Team | Sterilization temperature, pressure, exposure, or indicator thresholds change, or a new method is added. |
| **2. Database Access** | Backend / DBA Team | Database engine changes (e.g., in-memory → MongoDB/Mongoose → PostgreSQL), schema/index updates, or query optimization. |
| **3. Email Sending** | Operations / IT Communications Team | Switching SMTP provider, changing recipient escalation rules, or switching from email to in-app/SMS alerts. |

### Why This Violates SRP
- **Fragile changes**: Updating an SMTP template requires editing and re-testing the same class that enforces hospital sterilization safety thresholds.
- **Poor testability**: Calling `registerCycle()` cannot validate temperature rules without touching the hard-coded database map and SMTP configuration.
- **Tight coupling**: Concrete storage (`this.db`) and email config (`this.smtpConfig`) are constructed directly inside the class constructor.

### Refactored Structure
1. **[`CycleValidator`](./after/validators/CycleValidator.js)** — handles mandatory-field checks, indicator checks, equipment overrides, and delegates method-specific validation to a strategy.
2. **[`CycleRepository`](./after/abstractions/CycleRepository.js)** / **[`InMemoryCycleRepository`](./after/infrastructure/InMemoryCycleRepository.js)** — isolates all data lookup, ID prefix counting, and persistence.
3. **[`NotificationSender`](./after/abstractions/NotificationSender.js)** / **[`SmtpEmailSender`](./after/infrastructure/SmtpEmailSender.js)** / **[`InAppNotificationSender`](./after/infrastructure/InAppNotificationSender.js)** — isolates alert formatting and transport.
4. **[`CycleRegistrationService`](./after/services/CycleRegistrationService.js)** — orchestrates the workflow by coordinating the injected collaborators.

---

## 2. Class Diagrams

### Before Refactoring (Monolithic Class — SRP Violation)

```mermaid
classDiagram
    class CycleRegistrationManager {
        -db : Map & Array
        -smtpConfig : Object
        -sentEmails : Array
        +registerCycle(input, operator) Object
    }
    note for CycleRegistrationManager "Violates SRP:\n1. Validation\n2. Database Access\n3. Email Sending"
```

### After Refactoring (SRP + Strategy + Constructor Injection)

```mermaid
classDiagram
    class CycleRegistrationService {
        -validator : CycleValidator
        -cycleRepository : CycleRepository
        -notificationSender : NotificationSender
        +constructor(deps)
        +generateUniqueCycleId() string
        +registerCycle(input, operator) Object
    }

    class CycleValidator {
        -strategies : Map~string, CycleValidationStrategy~
        +registerStrategy(strategy) void
        +setStrategy(strategy) void
        +validateMandatoryFields(input) void
        +validateParameters(cycleData, equipment) Object
    }

    class CycleValidationStrategy {
        <<abstract>>
        +methodName : string*
        +validate(cycleData) string[]*
    }

    class SteamAutoclaveStrategy {
        +methodName : "Steam Autoclave"
        +validate(cycleData) string[]
    }

    class HydrogenPeroxidePlasmaStrategy {
        +methodName : "Hydrogen Peroxide Plasma"
        +validate(cycleData) string[]
    }

    class EthyleneOxideStrategy {
        +methodName : "Ethylene Oxide (EtO)"
        +validate(cycleData) string[]
    }

    class CycleRepository {
        <<abstract>>
        +findEquipmentById(id)*
        +countCyclesByPrefix(prefix)*
        +findByCycleId(cycleId)*
        +save(cycleRecord)*
    }

    class InMemoryCycleRepository {
        -equipment : Map
        -cycles : Array
        +findEquipmentById(id)
        +countCyclesByPrefix(prefix)
        +findByCycleId(cycleId)
        +save(cycleRecord)
    }

    class NotificationSender {
        <<abstract>>
        +send(notification)*
    }

    class SmtpEmailSender {
        -host : string
        -from : string
        -sentEmails : Array
        +send(notification)
    }

    class InAppNotificationSender {
        -alerts : Array
        +send(notification)
    }

    CycleRegistrationService --> CycleValidator : uses
    CycleRegistrationService --> CycleRepository : depends on abstraction
    CycleRegistrationService --> NotificationSender : depends on abstraction

    CycleValidator o-- CycleValidationStrategy : delegates to
    CycleValidationStrategy <|-- SteamAutoclaveStrategy
    CycleValidationStrategy <|-- HydrogenPeroxidePlasmaStrategy
    CycleValidationStrategy <|-- EthyleneOxideStrategy

    CycleRepository <|-- InMemoryCycleRepository
    NotificationSender <|-- SmtpEmailSender
    NotificationSender <|-- InAppNotificationSender
```

### Simple ASCII Sketch (Quick Reference)

```text
BEFORE:
+-------------------------------+
|  CycleRegistrationManager     |
|  - validation + switch()      |
|  - database access            |
|  - SMTP email sending         |
+-------------------------------+

AFTER:
                  +---------------------------+
                  | CycleRegistrationService  |
                  +---------------------------+
                   /            |            \
                  v             v             v
       +----------------+  +--------------+  +--------------------+
       | CycleValidator |  | <<abstract>> |  |    <<abstract>>    |
       +----------------+  | CycleRepo    |  | NotificationSender |
               |           +--------------+  +--------------------+
               v                  ^               ^          ^
   +------------------------+     |               |          |
   | <<abstract>>           |  InMemory      SmtpEmail    InApp
   | CycleValidationStrategy|  CycleRepo      Sender    Notification
   +------------------------+                             Sender
      ^        ^         ^
      |        |         |
   Steam    Plasma      EtO
  Strategy Strategy   Strategy
```

---

## 3. Strategy Pattern Implementation

- **Interface**: [`CycleValidationStrategy`](./after/strategies/CycleValidationStrategy.js) defines `methodName` and `validate(cycleData)`.
- **Interchangeable Algorithms**:
  1. [`SteamAutoclaveStrategy`](./after/strategies/SteamAutoclaveStrategy.js) — validates both 134°C high-temperature fast cycles and 121°C gravity cycles.
  2. [`HydrogenPeroxidePlasmaStrategy`](./after/strategies/HydrogenPeroxidePlasmaStrategy.js) — validates low-temperature thermal window (45–56°C), deep vacuum (≤ 0.5 bar), and 28 min exposure.
  3. [`EthyleneOxideStrategy`](./after/strategies/EthyleneOxideStrategy.js) — validates EtO temperature (50–60°C) and gas dwell time (≥ 55 min).
- **Context**: [`CycleValidator`](./after/validators/CycleValidator.js) looks up and invokes the appropriate strategy without a `switch` statement.

**Benefit (Open/Closed Principle)**: Adding a new sterilization method (e.g., `DryHeatStrategy`) only requires creating a new strategy class and registering it — zero edits to existing strategies or `CycleValidator`.

---

## 4. Constructor Injection & Dependency Inversion

In [`CycleRegistrationService`](./after/services/CycleRegistrationService.js):

```js
constructor({ validator, cycleRepository, notificationSender }) {
  if (!validator || !cycleRepository || !notificationSender) {
    throw new Error(
      'CycleRegistrationService requires validator, cycleRepository, and notificationSender.'
    );
  }
  this.validator = validator;
  this.cycleRepository = cycleRepository;
  this.notificationSender = notificationSender;
}
```

- The service **never calls `new InMemoryCycleRepository()` or `new SmtpEmailSender()`**.
- It depends on the `CycleRepository` and `NotificationSender` abstractions.
- **Proven in [`demo.js`](./demo.js)**:
  1. Production-style wiring with `SmtpEmailSender`.
  2. Seamless swap to `InAppNotificationSender` with zero changes to `CycleRegistrationService`.
  3. Unit-test wiring with a lightweight `SpyNotificationSender` test double verifying call arguments without touching any mail server.

---

## 5. Appropriate Use Cases for Factory, Adapter, Repository, and Builder

| Pattern | Appropriate Use Case in SterileTrack | Why It Fits |
|---|---|---|
| **Factory** | **Notification / Report Exporter Factory** (`createExporter('csv' \| 'pdf' \| 'xlsx')` or `createStrategy(methodName)`). | Centralizes object creation logic and eliminates scattered `if/else` or `switch` instantiation across controllers like `reportController.js`. |
| **Adapter** | **External Sterilizer Telemetry or Email Provider Adapter** (e.g., wrapping a third-party autoclave PLC/sensor API or SendGrid/SES SDK behind `NotificationSender.send()`). | Translates an incompatible external API shape into SterileTrack's internal contract without leaking vendor-specific code into services. |
| **Repository** | **`CycleRepository` / `EquipmentRepository`** abstracting Mongoose queries (`findEquipmentById`, `save`, `findByCycleId`). | Decouples business rules from MongoDB/Mongoose so queries live in one place and unit tests can swap in an in-memory repository. |
| **Builder** | **Compliance Report or Complex Cycle Record Builder** (e.g., `ComplianceReportBuilder().forDateRange(...).filterByEquipment(...).includeFailedOnly().withSummaryStats().build()`). | Constructs objects with many optional filters/sections cleanly step-by-step without telescoping constructors or error-prone parameter lists. |

---

## 6. Why Introducing a Pattern Without a Real Design Need Hurts Maintainability

Applying design patterns prematurely (violating **YAGNI** — *You Aren't Gonna Need It*) introduces real costs:

1. **Unnecessary Indirection**: Jumping through interfaces, factories, adapters, and wrappers just to trace a 5-line operation slows down debugging and code reviews.
2. **Higher Cognitive Load**: New developers must understand the pattern vocabulary and class hierarchy before they can locate the actual business logic.
3. **File & Boilerplate Explosion**: Turning a simple helper (like a single static formatter or a one-table lookup) into 4–5 classes adds maintenance surface with zero reuse benefit.
4. **Rigid Premature Abstractions**: Guessing future extension points incorrectly often forces awkward workarounds later — the wrong abstraction is harder to refactor than duplicated simple code.
5. **SterileTrack Example**: Using Strategy for `acceptanceCriteria.js` **pays off** because there are multiple evolving sterilization methods with distinct rules. By contrast, creating a full `AbstractSettingFactory` + `Builder` + `Adapter` just to read a hospital name string from the `Setting` model would be pure over-engineering.

> **Rule of thumb**: Start with simple, cohesive code. Introduce a pattern when concrete pain appears (repeated conditionals, multiple interchangeable implementations, hard-to-test dependencies, or complex construction).

---

## 7. Short Design Rationale

This refactoring applies **SRP** to isolate the three independent reasons for change (validation rules, persistence, and notifications), **Strategy** (supporting **OCP**) to replace rigid conditional branching in sterilization validation with pluggable algorithms, and **DIP via Constructor Injection** so `CycleRegistrationService` can switch seamlessly between SMTP emails, in-app alerts, and unit-test doubles. Meanwhile, keeping simple operations free of speculative patterns prevents unnecessary complexity and preserves readability.

---

## How to Run the Verification Demo

From the repository root:

```bash
node "Assignments/Assignment 10/demo.js"
```

Or inside `Assignments/Assignment 10`:

```bash
npm run demo
```
