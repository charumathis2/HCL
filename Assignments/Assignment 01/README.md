# Assignment 01 – Student Functional Interfaces

## Objective
To understand and implement Java Functional Interfaces using a Student Management example.

## Concepts Covered
- Predicate – Filters students based on marks.
- Function – Converts student objects into formatted strings.
- Consumer – Displays student information.
- ArrayList – Stores student records.
- Lambda Expressions – Implements functional interface methods.

## Implementation
The program creates a list of 10 students and filters students who scored 50 or above. Their details are then formatted and displayed using functional interfaces.

## Expected Output
Displays the details of students who scored 50 or above.

## Technologies Used
- Java 17
- VS Code

## How to Run
Compile and execute the Java files using the following commands from the HCL root folder:

```bash
javac -Xlint:all -d out "Assignments/Assignment 01/Student.java" "Assignments/Assignment 01/StudentProcessor.java"
java -cp out StudentProcessor
```