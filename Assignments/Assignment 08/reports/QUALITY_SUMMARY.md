# Assignment 08 — Test and Code Quality Summary

## 1. Unit Testing Results

Testing was performed using JUnit 5 and Mockito.

| Test Class | Tests Executed | Passed | Failed |
|---|---:|---:|---:|
| GradeCalculatorTest | 8 | 8 | 0 |
| StudentServiceTest | 4 | 4 | 0 |
| StudentControllerTest | 2 | 2 | 0 |
| **Total** | **14** | **14** | **0** |

All 14 tests passed successfully.

## 2. Test Coverage Report

Tool: JaCoCo 0.8.14

| Metric | Coverage |
|---|---:|
| Instruction Coverage | 96% |
| Branch Coverage | 91% |

- GradeCalculator: 100% instruction and branch coverage.
- StudentService: 100% instruction coverage and 75% branch coverage.
- StudentController: 100% instruction coverage.
- Student: 100% instruction coverage.

### What Coverage Proves

Coverage indicates which instructions and branches were executed during testing.

### What Coverage Does Not Prove

High coverage does not guarantee that the application is free from defects. It does not prove that every possible input, integration scenario, or business requirement has been tested.

## 3. Code Quality Analysis

Tool: Checkstyle 9.3  
Ruleset: sun_checks.xml

| Metric | Result |
|---|---:|
| Files analyzed | 6 |
| Errors reported | 76 |
| Warnings | 0 |
| Informational findings | 0 |

### Observed Finding Categories

| Category | Severity | Explanation |
|---|---|---|
| Missing Javadoc | Low | Documentation is missing for fields and methods. |
| WhitespaceAround | Low | Spacing does not follow the configured formatting rules. |
| FinalParameters | Low | Method or constructor parameters are not declared final. |
| HiddenField | Medium | Constructor parameters hide class fields with identical names. |

Severity here represents a practical maintainability assessment, not a security or functional defect rating.

The Checkstyle report labels all 76 findings as errors under its configured rules. They are coding-standard violations and are not confirmed runtime defects.

## 4. Defect and Quality Summary

- All 14 automated tests passed.
- No test failures or execution errors were reported.
- JaCoCo reported 96% instruction coverage and 91% branch coverage.
- Checkstyle identified coding-standard and maintainability issues.
- Constructor parameter naming, documentation, and formatting can be improved.
- No functional defect was confirmed by this analysis.

## 5. Conclusion

JUnit 5, Mockito, MockMvc, JaCoCo, and Checkstyle were used to evaluate the application.

The application passed all automated tests. Coverage results demonstrate substantial execution of the application code, while Checkstyle identified areas for improving code readability, documentation, and consistency.