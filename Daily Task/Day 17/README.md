# Day 17 – Java 9–21 Features + Immutable Collections & Modern APIs

## Objective
To understand and implement modern Java features using records, sealed interfaces, pattern matching, switch expressions, text blocks, immutable collections, and modern String APIs.

## Concepts Covered

1. **Records**
   - Created `Circle`, `Rectangle`, `Triangle`, and `Invoice` records.
   - Used compact constructors to validate dimensions.

2. **Sealed Interfaces**
   - Created a sealed `Shape` interface with permitted implementations: `Circle`, `Rectangle`, and `Triangle`.

3. **Switch Expressions and Pattern Matching**
   - Implemented `calculateArea()` using a pattern-matching switch expression to calculate the area of each shape.

4. **Text Blocks**
   - Generated a formatted invoice email using a Java text block and `.formatted()`.

5. **Immutable Collections**
   - Used `List.of()`, `Set.of()`, and `Map.of()`.
   - Explored immutable collection behaviour and `UnsupportedOperationException`.

6. **Modern String Methods**
   - `strip()` – removes leading and trailing whitespace.
   - `isBlank()` – checks whether a string is empty or contains only whitespace.
   - `lines()` – processes a multi-line string line by line.
   - `repeat()` – repeats a string.

7. **var**
   - Used local variable type inference.

8. **Pattern Matching with instanceof**
   - Checked an object's type and accessed it without an explicit cast.

## Practical Implementation

Created `ModernJavaLab.java` to demonstrate shape-area calculations, invoice email generation, immutable collections, String methods, local variable type inference, and pattern matching.

## Technologies
- Java 24 (using standard Java 21 features)
- VS Code

## Execution

Compile:

```bash
javac -d out "Daily Task/Day 17/ModernJavaLab.java"
```

Run:

```bash
java -cp out ModernJavaLab
```

## Outcome
Successfully implemented and executed the Day 17 practical tasks using modern Java language features and APIs.