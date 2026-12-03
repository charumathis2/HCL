# Assignment 02 – Modern Java (Java 8–21)

## Objective
To explore modern Java features and apply them through practical programming examples.

## Concepts Covered
- Stream API
- Lambda Expressions
- Optional Class
- Text Blocks
- Switch Expressions
- String Formatting
- DoubleSummaryStatistics

## Implementation

### 1. StudentStreamAnalysis.java
Uses the Stream API to process student records, count passed students, and calculate maximum and average marks.

### 2. StudentSearch.java
Uses Optional and findFirst() to search for a student by ID and handle cases where the student is not found.

### 3. StudentReport.java
Uses Text Blocks, Switch Expressions, and formatted strings to generate student reports with grades.

## Technologies Used
- Java 17
- VS Code

## How to Run
Compile and execute from the HCL root folder:

```bash
javac -d out "Assignments/Assignment 01/Student.java" "Assignments/Assignment 02/StudentStreamAnalysis.java" "Assignments/Assignment 02/StudentSearch.java" "Assignments/Assignment 02/StudentReport.java"

java -cp out StudentStreamAnalysis
java -cp out StudentSearch
java -cp out StudentReport
```