# Day 18 – Relational Database Concepts
## Normalisation Workshop: College Registrations

### 1. Problem Statement

The original `college_registrations` spreadsheet stores student, course, faculty and fee information in one table.

Example columns:

| StudentID | StudentName | CourseID | CourseName | FacultyID | FacultyName | Fee |
|---|---|---|---|---|---|---:|
| S101 | Arun | C01 | Java | F01 | Kumar | 5000 |
| S101 | Arun | C02 | SQL | F02 | Priya | 4000 |
| S102 | Meena | C01 | Java | F01 | Kumar | 5000 |

This structure creates data redundancy and insertion, update and deletion anomalies.

### 2. First Normal Form (1NF)

Rules:
- Each column contains atomic (single) values.
- No repeating groups or multiple values in one cell.
- Each row can be uniquely identified.

The original table satisfies 1NF because every cell contains a single value. The combination of StudentID and CourseID identifies each registration.

### 3. Second Normal Form (2NF)

Rules:
- Must satisfy 1NF.
- Every non-key attribute must depend on the whole candidate key, not just part of it.

The original composite key is (StudentID, CourseID).

Partial dependencies:
- StudentID → StudentName
- CourseID → CourseName, FacultyID, Fee

To remove partial dependencies, split the table into:

**STUDENT**

| StudentID (PK) | StudentName |
|---|---|
| S101 | Arun |
| S102 | Meena |

**COURSE**

| CourseID (PK) | CourseName | FacultyID | FacultyName | Fee |
|---|---|---|---|---:|
| C01 | Java | F01 | Kumar | 5000 |
| C02 | SQL | F02 | Priya | 4000 |

**REGISTRATION**

| StudentID (PK, FK) | CourseID (PK, FK) |
|---|---|
| S101 | C01 |
| S101 | C02 |
| S102 | C01 |

### 4. Third Normal Form (3NF)

Rules:
- Must satisfy 2NF.
- No transitive dependencies: non-key attributes must not depend on other non-key attributes.

In the COURSE table:
- CourseID → FacultyID
- FacultyID → FacultyName

Therefore, FacultyName depends on CourseID through FacultyID. This is a transitive dependency.

To remove it, create a separate FACULTY table.

**FACULTY**

| FacultyID (PK) | FacultyName |
|---|---|
| F01 | Kumar |
| F02 | Priya |

**Final COURSE table**

| CourseID (PK) | CourseName | FacultyID (FK) | Fee |
|---|---|---|---:|
| C01 | Java | F01 | 5000 |
| C02 | SQL | F02 | 4000 |

### 5. Final 3NF Database Design

1. STUDENT(StudentID PK, StudentName)
2. FACULTY(FacultyID PK, FacultyName)
3. COURSE(CourseID PK, CourseName, FacultyID FK, Fee)
4. REGISTRATION(StudentID PK/FK, CourseID PK/FK)

**Relationships:**
- One student can register for many courses.
- One course can have many students.
- Student and Course have a many-to-many relationship resolved using REGISTRATION.
- One faculty member can teach many courses.

### 6. Data Anomalies

- **Insertion anomaly:** Faculty or course details cannot easily be stored without a registration row in the original table.
- **Update anomaly:** Updating a faculty name requires changing multiple rows.
- **Deletion anomaly:** Deleting the last registration for a course may also remove the only stored course and faculty details.

### 7. Conclusion

The original spreadsheet was normalised into 3NF by separating Student, Faculty, Course and Registration data. This reduces duplication, prevents anomalies and improves data consistency.

### 8. RDBMS vs NoSQL

| RDBMS | NoSQL |
|---|---|
| Stores data in structured tables | Stores data in document, key-value, graph or column formats |
| Uses SQL | Uses database-specific query methods |
| Supports relationships using keys | Often supports flexible or denormalised data models |
| Suitable for structured data and transactions | Suitable for flexible, rapidly changing or large-scale data |
| Examples: MySQL, PostgreSQL | Examples: MongoDB, Cassandra |

**RDBMS use cases:** Banking systems, college management systems, e-commerce orders and inventory management.

**NoSQL use cases:** Real-time analytics, social media feeds, IoT data and applications with flexible document structures.

**Conclusion:** RDBMS is preferable when data consistency, relationships and transactions are important. NoSQL is useful when flexible schemas and horizontal scalability are major requirements.