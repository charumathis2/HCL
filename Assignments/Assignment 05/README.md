# Assignment 5 – SQL and Database

## Student Course Enrollment Management System

### 1. Objective
To design and implement a relational database using MySQL with Student, Course, and Enrollment tables.

### 2. Database Design
Created three tables:
- **Student:** Stores student details.
- **Course:** Stores course information.
- **Enrollment:** Connects students with courses using foreign keys.

### 3. SQL Concepts Implemented
- Primary Keys and Foreign Keys
- INSERT and SELECT statements
- WHERE, IN, BETWEEN and LIKE
- INNER JOIN and LEFT JOIN
- GROUP BY and HAVING
- COUNT() and AVG()
- Transactions using COMMIT and ROLLBACK

### 4. Normalization
The database is organized into separate tables to reduce data duplication and improve consistency.

- **First Normal Form (1NF):** Each column contains atomic values, and each table has a primary key.
- **Second Normal Form (2NF):** Non-key attributes depend on the whole primary key. Enrollment has its own primary key, and student and course details are stored separately.
- **Third Normal Form (3NF):** Student and course information are stored in their respective tables, avoiding unnecessary dependencies between unrelated attributes.

### 5. Transaction Behavior
Transactions were demonstrated using the Enrollment table.

- **COMMIT:** Permanently saves changes made during a transaction.
- **ROLLBACK:** Cancels uncommitted changes and restores the previous state.

The test confirmed that committed records remain stored, while rolled-back records are not saved.

### 6. Result
Successfully designed and implemented the Student Course Enrollment Database using MySQL. All required SQL queries, joins, aggregate reports, and transaction demonstrations were performed.

### 7. Submission Files
- assignment5.sql
- schema_diagram.md
- README.md
- Screenshots/
