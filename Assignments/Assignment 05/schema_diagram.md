
# Student Course Enrollment Database – Schema

## 1. Student Table
- StudentID – Primary Key
- StudentName
- Email – Unique
- Age
- Department

## 2. Course Table
- CourseID – Primary Key
- CourseName
- Credits
- Instructor

## 3. Enrollment Table
- EnrollmentID – Primary Key
- StudentID – Foreign Key → Student.StudentID
- CourseID – Foreign Key → Course.CourseID
- EnrollmentDate
- Marks

## Relationship Diagram

```text
+------------------+
|     STUDENT      |
+------------------+
| PK StudentID     |
| StudentName      |
| Email            |
| Age              |
| Department       |
+------------------+
         |
         | 1
         |
         | M
+------------------+
|    ENROLLMENT    |
+------------------+
| PK EnrollmentID  |
| FK StudentID     |
| FK CourseID      |
| EnrollmentDate   |
| Marks            |
+------------------+
         | M
         |
         | 1
         |
+------------------+
|      COURSE      |
+------------------+
| PK CourseID      |
| CourseName       |
| Credits          |
| Instructor       |
+------------------+
```

## Relationships
- One student can enroll in many courses.
- One course can have many students.
- Enrollment connects Student and Course through a many-to-many relationship.
