# Stack Trace Analysis

## 1. Sample Stack Trace

```text
Exception in thread "main" java.lang.IllegalArgumentException: Discount must be between 0 and 100
    at com.charumathi.app.DiscountCalculator.calculateFinalPrice(DiscountCalculator.java:12)
    at com.charumathi.app.Main.main(Main.java:9)
```

## 2. Exception Type

`IllegalArgumentException`

This exception occurs when a method receives an argument that is outside the allowed range.

## 3. Likely Source of the Exception

The exception originates in the `calculateFinalPrice()` method of `DiscountCalculator.java`.

The discount percentage must be between 0 and 100. If an invalid value is passed, the validation condition throws an `IllegalArgumentException`.

## 4. Next Debugging Steps

1. Open `DiscountCalculator.java`.
2. Navigate to the line mentioned in the stack trace.
3. Place a breakpoint at the validation condition.
4. Inspect the value of `discountPercent`.
5. Check `Main.java` to identify where the invalid argument was passed.
6. Correct the input or handle the exception appropriately.

## 5. Conclusion

Stack traces help identify the exception type and the location where an error occurred. By inspecting the relevant source code and input values, the cause of the exception can be identified and corrected.