# Optional & Date/Time API – Notes

## 1. Optional API

`Optional<T>` is a container that may or may not contain a non-null value. It helps reduce explicit null checks.

### Creating Optional objects

- `Optional.of(value)` – Creates an Optional with a non-null value. Throws `NullPointerException` if the value is null.
- `Optional.ofNullable(value)` – Creates an Optional that may contain a value or be empty.
- `Optional.empty()` – Creates an empty Optional.

### Important methods

| Method | Purpose |
|---|---|
| `map()` | Transforms a value inside Optional |
| `flatMap()` | Transforms a value and avoids nested Optional |
| `orElse()` | Returns a default value if empty |
| `orElseGet()` | Uses a supplier to generate a default value if empty |
| `orElseThrow()` | Throws an exception if empty |

### When not to use Optional

- Avoid using Optional as a class field.
- Avoid using Optional as a method parameter.
- Prefer Optional as a method return type when a result may be absent.
- Do not use Optional just to replace every null reference.

## 2. Java Date/Time API

The `java.time` package provides modern classes for handling dates and times.

| Class | Purpose |
|---|---|
| `LocalDate` | Date without time or timezone |
| `LocalTime` | Time without date or timezone |
| `LocalDateTime` | Date and time without timezone |
| `ZonedDateTime` | Date and time with timezone |
| `Period` | Date-based difference in years, months and days |
| `Duration` | Time-based difference in seconds and nanoseconds |
| `DateTimeFormatter` | Formats and parses dates and times |

## 3. Date and Time Operations

- `plusDays()` – Adds days.
- `minusDays()` – Subtracts days.
- `plusMonths()` – Adds months.
- `isBefore()` – Checks whether a date is earlier.
- `isAfter()` – Checks whether a date is later.
- `ChronoUnit.DAYS.between()` – Calculates the number of days between dates.

## 4. Timezone Conversion

Use `ZoneId.of()` to specify a timezone.

Example:
- IST: `Asia/Kolkata`
- UTC: `UTC`

Use `withZoneSameInstant()` to convert a ZonedDateTime while preserving the same instant.

## 5. Subscription Calculator

The subscription calculator demonstrates:
- Expiry date calculation.
- Days remaining calculation.
- Grace period end date.
- Active subscription checking.

## 6. Optional Lookup Service

The lookup service demonstrates:
- Returning `Optional<User>` from `findById()`.
- Handling missing users safely.
- Using `orElseThrow()` with a custom `UserNotFoundException`.

## 7. Best Practices

- Prefer `java.time` over legacy date/time classes.
- Avoid returning null from methods.
- Use Optional for potentially absent return values.
- Use meaningful exception messages.
- Use timezone-aware types when timezone information matters.

**Important:** Avoid `java.util.Date` in this task.