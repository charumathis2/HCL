# Debugging Report

## 1. Application Description

The Discount Calculator application calculates the final price after applying a percentage discount.

## 2. Logical Defect Introduced

A logical error was deliberately introduced in the discount calculation.

**Incorrect statement:**

```java
double discountAmount = originalPrice * discountPercent / 10.0;
```

For an original price of Rs. 2500 and a discount of 10%, the incorrect formula calculated the discount as Rs. 2500 instead of Rs. 250.

## 3. Debugging Process

A breakpoint was placed on the discount calculation statement in `DiscountCalculator.java`.

The application was executed using the VS Code debugger. The input variables were inspected during execution.

**Variable values:**

| Variable | Value |
|---|---:|
| originalPrice | 2500.0 |
| discountPercent | 10.0 |
| discountAmount | 2500.0 |

The incorrect formula produced the following output:

```text
Original Price: Rs. 2500.00
Discount: 10%
Final Price: Rs. 0.00
```

## 4. Correction

The incorrect divisor was identified and corrected.

**Incorrect:**

```java
double discountAmount = originalPrice * discountPercent / 10.0;
```

**Correct:**

```java
double discountAmount = originalPrice * discountPercent / 100.0;
```

After correction, the application produced the correct final price of Rs. 2250.00.

## 5. Conclusion

Using breakpoints and variable inspection helped identify the logical error. The calculation was corrected by using 100 as the divisor instead of 10.