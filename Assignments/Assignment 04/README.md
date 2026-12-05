# Assignment 4 — Maven, IDE, and Debugging

**Student:** Charumathi S  
**Programme:** B.Tech Artificial Intelligence and Data Science  
**Institution:** Bannari Amman Institute of Technology  
**Batch:** 2023–2027

## Problem Statement

Create a Maven Java project using the standard directory structure, add an external dependency, execute Maven build phases, debug a logical defect using IDE debugging facilities, and analyse a stack trace.

## Project Description

A Discount Calculator application was developed using Java. It calculates the final price after applying a percentage discount.

JUnit 5 is used to perform automated unit testing and verify the application's functionality.

## External Dependency

**JUnit Jupiter 5.11.4**

JUnit is used for writing and executing automated unit tests. It provides assertions such as `assertEquals()` and `assertThrows()` to verify expected results.

## Maven Commands Executed

- `mvn compile` – Compiles the application source files.
- `mvn test` – Executes the automated test cases.
- `mvn clean test` – Cleans previous build files and runs tests again.
- `mvn package` – Packages the application into a JAR file.

## Test Cases

1. Calculates a 10% discount correctly.
2. Handles zero discount.
3. Handles 100% discount.
4. Rejects negative original prices.
5. Rejects discounts greater than 100%.

## Expected Application Output

```text
Original Price: Rs. 2500.00
Discount: 10%
Final Price: Rs. 2250.00
```

## Learning Outcome

This assignment helped me understand Maven project structure, dependency management, build lifecycle phases, automated testing, IDE debugging, and stack trace analysis.