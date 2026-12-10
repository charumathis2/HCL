
-- =================================================
-- ASSIGNMENT 5: SQL AND DATABASE
-- STUDENT COURSE ENROLLMENT MANAGEMENT SYSTEM
-- =================================================

CREATE DATABASE IF NOT EXISTS assignment5_db;
USE assignment5_db;

-- 1. DROP TABLES (for clean setup)
DROP TABLE IF EXISTS Enrollment;
DROP TABLE IF EXISTS Student;
DROP TABLE IF EXISTS Course;

-- 2. CREATE STUDENT TABLE
CREATE TABLE Student (
    StudentID INT PRIMARY KEY AUTO_INCREMENT,
    StudentName VARCHAR(100) NOT NULL,
    Email VARCHAR(100) UNIQUE,
    Age INT,
    Department VARCHAR(50)
);

-- 3. CREATE COURSE TABLE
CREATE TABLE Course (
    CourseID INT PRIMARY KEY AUTO_INCREMENT,
    CourseName VARCHAR(100) NOT NULL,
    Credits INT NOT NULL,
    Instructor VARCHAR(100)
);

-- 4. CREATE ENROLLMENT TABLE
CREATE TABLE Enrollment (
    EnrollmentID INT PRIMARY KEY AUTO_INCREMENT,
    StudentID INT NOT NULL,
    CourseID INT NOT NULL,
    EnrollmentDate DATE NOT NULL,
    Marks DECIMAL(5,2),
    FOREIGN KEY (StudentID) REFERENCES Student(StudentID),
    FOREIGN KEY (CourseID) REFERENCES Course(CourseID),
    UNIQUE (StudentID, CourseID)
);

-- 5. INSERT 10 STUDENTS
INSERT INTO Student (StudentName, Email, Age, Department) VALUES
('Arun Kumar', 'arun@gmail.com', 20, 'Computer Science'),
('Priya Sharma', 'priya@gmail.com', 21, 'Information Technology'),
('Rahul Raj', 'rahul@gmail.com', 20, 'Computer Science'),
('Divya S', 'divya@gmail.com', 22, 'Electronics'),
('Karthik M', 'karthik@gmail.com', 21, 'Information Technology'),
('Sneha R', 'sneha@gmail.com', 20, 'Computer Science'),
('Vijay Kumar', 'vijay@gmail.com', 22, 'Mechanical'),
('Ananya P', 'ananya@gmail.com', 21, 'Electronics'),
('Ajay S', 'ajay@gmail.com', 20, 'Computer Science'),
('Meena K', 'meena@gmail.com', 22, 'Information Technology');

-- 6. INSERT 5 COURSES
INSERT INTO Course (CourseName, Credits, Instructor) VALUES
('Java Programming', 4, 'Mr. Kumar'),
('Database Management', 3, 'Ms. Priya'),
('Web Development', 4, 'Mr. Raj'),
('Data Structures', 3, 'Ms. Divya'),
('Computer Networks', 3, 'Mr. Anand');

-- 7. INSERT ENROLLMENT RECORDS
INSERT INTO Enrollment
(StudentID, CourseID, EnrollmentDate, Marks) VALUES
(1, 1, '2026-06-01', 85.00),
(1, 2, '2026-06-02', 90.00),
(2, 1, '2026-06-01', 78.00),
(2, 3, '2026-06-03', 88.00),
(3, 2, '2026-06-02', 92.00),
(3, 4, '2026-06-04', 80.00),
(4, 3, '2026-06-03', 75.00),
(5, 1, '2026-06-01', 89.00),
(5, 5, '2026-06-05', 84.00),
(6, 4, '2026-06-04', 95.00),
(7, 5, '2026-06-05', 72.00),
(8, 2, '2026-06-02', 87.00),
(9, 1, '2026-06-01', 91.00),
(10, 3, '2026-06-03', 86.00);

-- 8. VERIFY RECORDS
SELECT * FROM Student;
SELECT * FROM Course;
SELECT * FROM Enrollment;

-- 9. WHERE
SELECT * FROM Student
WHERE Department = 'Computer Science';

-- 10. IN
SELECT * FROM Student
WHERE Department IN ('Electronics', 'Mechanical');

-- 11. BETWEEN
SELECT * FROM Student
WHERE Age BETWEEN 20 AND 21;

-- 12. LIKE
SELECT * FROM Student
WHERE StudentName LIKE 'A%';

SELECT * FROM Course
WHERE CourseName LIKE '%Data%';

-- 13. INNER JOIN
SELECT s.StudentID, s.StudentName,
       c.CourseName, e.Marks
FROM Student s
INNER JOIN Enrollment e
ON s.StudentID = e.StudentID
INNER JOIN Course c
ON e.CourseID = c.CourseID;

-- 14. LEFT JOIN
SELECT s.StudentID, s.StudentName,
       c.CourseName, e.Marks
FROM Student s
LEFT JOIN Enrollment e
ON s.StudentID = e.StudentID
LEFT JOIN Course c
ON e.CourseID = c.CourseID;

-- 15. GROUP BY, COUNT AND AVG
SELECT c.CourseID, c.CourseName,
       COUNT(e.StudentID) AS TotalStudents,
       AVG(e.Marks) AS AverageMarks
FROM Course c
INNER JOIN Enrollment e
ON c.CourseID = e.CourseID
GROUP BY c.CourseID, c.CourseName;

-- 16. HAVING
SELECT c.CourseName,
       COUNT(e.StudentID) AS TotalStudents,
       ROUND(AVG(e.Marks), 2) AS AverageMarks
FROM Course c
INNER JOIN Enrollment e
ON c.CourseID = e.CourseID
GROUP BY c.CourseID, c.CourseName
HAVING AVG(e.Marks) > 85;

-- 17. TRANSACTION: COMMIT
START TRANSACTION;

INSERT INTO Enrollment
(StudentID, CourseID, EnrollmentDate, Marks)
VALUES (7, 2, '2026-06-10', 88.00);

COMMIT;

SELECT * FROM Enrollment
WHERE StudentID = 7 AND CourseID = 2;

-- 18. TRANSACTION: ROLLBACK
START TRANSACTION;

INSERT INTO Enrollment
(StudentID, CourseID, EnrollmentDate, Marks)
VALUES (8, 5, '2026-06-11', 90.00);

ROLLBACK;

-- Verify rolled-back record does not exist
SELECT * FROM Enrollment
WHERE StudentID = 8 AND CourseID = 5;

-- =================================================
-- END OF ASSIGNMENT 5
-- =================================================
