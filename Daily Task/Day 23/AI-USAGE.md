
# Day 23 - AI Integration and Validation

## 1. Java Stream Pipeline Validation

### Test Dataset

| Student | Department | Marks |
|---|---|---:|
| Arun | CSE | 85 |
| Bala | IT | 70 |
| Charan | CSE | 92 |
| Divya | IT | 88 |
| Esha | ECE | 65 |

### Pipeline 1: Find Students Scoring Above 80

**Requirement:** Display students whose marks are greater than 80.

**AI-generated approach:**
```java
students.stream()
    .filter(s -> s.getMarks() > 80)
    .collect(Collectors.toList());
```

**Validation:** Passed. It correctly returned Arun, Charan and Divya.

### Pipeline 2: Count Students by Department

**Requirement:** Count students in each department.

**Incorrect AI-generated approach:**
```java
students.stream()
    .collect(Collectors.groupingBy(
        Student::getDepartment,
        Collectors.toList()
    ));
```

**Problem:** This groups students into lists but does not calculate department counts.

**Corrected approach:**
```java
students.stream()
    .collect(Collectors.groupingBy(
        Student::getDepartment,
        Collectors.counting()
    ));
```

**Validation:** Passed.

Expected result: CSE=2, IT=2, ECE=1.

### Pipeline 3: Calculate Average Marks by Department

**Incorrect AI-generated approach:**
```java
students.stream()
    .collect(Collectors.groupingBy(
        Student::getDepartment,
        Collectors.summingInt(Student::getMarks)
    ));
```

**Problem:** This calculates the total marks, not the average marks.

**Corrected approach:**
```java
students.stream()
    .collect(Collectors.groupingBy(
        Student::getDepartment,
        Collectors.averagingInt(Student::getMarks)
    ));
```

**Validation:** Passed.

Expected result: CSE=88.5, IT=79.0, ECE=65.0.

## 2. Java Validation Summary

| Pipeline | Validation |
|---|---|
| Filter students above 80 | Passed |
| Count by department | Corrected and passed |
| Average by department | Corrected and passed |

All three pipelines were checked against the known test dataset.


---

## 3. SQL Report Validation

### Test Database

Database: `day23_ai_validation`

- Students: 5 records
- Courses: 3 records
- Enrollments: 5 records

### Report 1: Enrollment Count by Course

**Requirement:** Display the number of enrollments for each course.

**SQL approach:**
```sql
SELECT c.course_name, COUNT(e.enrollment_id) AS total_enrollments
FROM Courses c
INNER JOIN Enrollments e
    ON c.course_id = e.course_id
GROUP BY c.course_name;
```

**Expected result:**
- Java: 2
- SQL: 2
- Python: 1

**Validation:** Passed.

### Report 2: Students Without Enrollments

**Requirement:** Find students who have not enrolled in any course.

**Incorrect AI-generated query:**
```sql
SELECT s.student_name
FROM Students s
INNER JOIN Enrollments e
    ON s.student_id = e.student_id;
```

**Problem:** INNER JOIN excludes students without matching enrollments. It also returns Arun twice because he has two enrollments.

**Corrected query:**
```sql
SELECT s.student_name
FROM Students s
LEFT JOIN Enrollments e
    ON s.student_id = e.student_id
WHERE e.enrollment_id IS NULL;
```

**Expected result:** Esha.

**Validation:** Passed.

### Report 3: Courses with More Than One Enrollment

**Requirement:** Display courses having more than one enrollment.

**Incorrect AI-generated query:**
```sql
SELECT c.course_name, COUNT(e.enrollment_id)
FROM Courses c
INNER JOIN Enrollments e
    ON c.course_id = e.course_id
WHERE COUNT(e.enrollment_id) > 1
GROUP BY c.course_name;
```

**Problem:** WHERE cannot filter aggregate results. It produced ERROR 1111: Invalid use of group function.

**Corrected query:**
```sql
SELECT c.course_name, COUNT(e.enrollment_id) AS total_enrollments
FROM Courses c
INNER JOIN Enrollments e
    ON c.course_id = e.course_id
GROUP BY c.course_name
HAVING COUNT(e.enrollment_id) > 1;
```

**Expected result:**
- Java: 2
- SQL: 2

**Validation:** Passed.

## 4. SQL Validation Summary

| Report | Validation |
|---|---|
| Enrollment count by course | Passed |
| Students without enrollments | Corrected and passed |
| Courses with more than one enrollment | Corrected and passed |

All SQL reports were executed in MySQL and checked against the known test data.

## 5. Key Learnings

1. AI-generated code must be tested before accepting it.
2. Streams should use the correct collectors for the required result.
3. INNER JOIN excludes unmatched records; LEFT JOIN preserves left-side records.
4. WHERE filters rows before grouping; HAVING filters groups after aggregation.
5. Expected results help identify incorrect AI-generated logic.
