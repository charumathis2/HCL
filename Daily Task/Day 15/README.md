# Day 15 – Optional & Date/Time API

## Objective
Learn Java Optional patterns and the modern Java Date/Time API.

## Topics Covered

### Optional API
- Optional.of()
- Optional.ofNullable()
- Optional.empty()
- map() and flatMap()
- orElse() and orElseGet()
- orElseThrow()
- Custom exceptions
- Safe null handling

### Java Date/Time API
- LocalDate
- LocalTime
- LocalDateTime
- ZonedDateTime
- Period
- Duration
- DateTimeFormatter
- IST and UTC conversion

## Practical Implementations

### 1. OptionalDemo.java
Demonstrates Optional creation, transformation, fallback values and exception handling.

### 2. Date and Time Demos
- DateDemo.java
- DateTimeDemo.java
- PeriodDurationDemo.java
- TimeZoneDemo.java
- DateFormatterDemo.java

### 3. Subscription Calculator
- Subscription.java
- SubscriptionCalculator.java
- Calculates expiry dates
- Calculates days remaining
- Calculates grace period end dates
- Checks subscription status

### 4. Optional Lookup Service
- User.java
- UserRepository.java
- UserService.java
- UserNotFoundException.java

The repository uses Optional for find-by-ID operations, and the service uses orElseThrow() with a custom exception.

## Conclusion
Practiced safe null handling with Optional and date/time calculations using java.time.