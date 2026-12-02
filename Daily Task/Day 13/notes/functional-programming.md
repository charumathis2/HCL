# Day 13 – Functional Programming

## 1. Lambda Expressions
Lambda expressions provide a concise way to implement functional interfaces.

Example:
```java
Predicate<Product> affordable = p -> p.getPrice() < 30000;
```

## 2. Built-in Functional Interfaces

- **Predicate:** Tests a condition and returns boolean.
- **Function:** Accepts an input and produces an output.
- **Consumer:** Accepts an input and performs an operation.
- **Supplier:** Provides a value without accepting input.

## 3. Predicate Composition

- `and()` – Both conditions must be true.
- `or()` – At least one condition must be true.
- `negate()` – Reverses the condition.

## 4. Function Composition

- `andThen()` – Executes the current function first, followed by another function.
- `compose()` – Executes the supplied function first, followed by the current function.

## 5. Method References

Four types:

1. Static method reference – `String::valueOf`
2. Instance method of a particular object – `System.out::println`
3. Instance method of an arbitrary object – `String::toLowerCase`
4. Constructor reference – `ArrayList::new`

## 6. Effectively Final Variable Capture

A lambda can access a local variable if it is final or effectively final.

Example:
```java
double minimumPrice = 1000;
Predicate<Product> filter = p -> p.getPrice() >= minimumPrice;
```

## 7. Custom Functional Interface

A functional interface contains exactly one abstract method.

Example:
```java
@FunctionalInterface
public interface ProductRule {
    boolean test(Product product);
}
```

## 8. Project Integration

The Farmers' Crop Marketplace already uses lambda expressions, streams, and method references in its service and application code.

No anonymous inner classes or explicit Strategy implementations were found in the inspected files