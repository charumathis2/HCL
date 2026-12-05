
# Output and Test Evidence

## 1. Application Output

The Discount Calculator application was executed successfully.

```text
Original Price: Rs. 2500.00
Discount: 10%
Final Price: Rs. 2250.00
```

## 2. Automated Test Cases

The following five test cases were implemented using JUnit 5.

| Test Case | Expected Result |
|---|---|
| 10% discount on Rs. 2500 | Rs. 2250 |
| 0% discount | Original price unchanged |
| 100% discount | Zero |
| Negative original price | IllegalArgumentException |
| Discount greater than 100% | IllegalArgumentException |

## 3. Maven Test Results

The following results were obtained after executing `mvn clean test`.

```text
Tests run: 5
Failures: 0
Errors: 0
Skipped: 0
BUILD SUCCESS
```

## 4. Maven Build Verification

The following Maven commands were executed successfully:

```powershell
mvn compile
mvn test
mvn clean test
mvn package
```

All commands completed with `BUILD SUCCESS`.

## 5. Generated JAR File

Maven generated the following JAR file inside the `target` directory:

`assignment-04-maven-debugging-1.0-SNAPSHOT.jar`

## 6. Conclusion

The application was compiled, tested, debugged, and packaged successfully. All five automated test cases passed without failures or errors.