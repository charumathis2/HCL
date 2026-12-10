
CREATE DATABASE IF NOT EXISTS assessment2_db;
USE assessment2_db;

-- 1. CREATE TABLES

CREATE TABLE Student (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50),
    email VARCHAR(100) UNIQUE,
    admission_date DATE
);

CREATE TABLE Course (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    course_fee DECIMAL(10,2) CHECK (course_fee >= 0)
);

CREATE TABLE Enrollment (
    enrollment_id INT PRIMARY KEY,
    student_id INT,
    course_id INT,
    enrollment_date DATE,
    status VARCHAR(20),
    FOREIGN KEY (student_id) REFERENCES Student(student_id),
    FOREIGN KEY (course_id) REFERENCES Course(course_id),
    CHECK (status IN ('ENROLLED', 'COMPLETED', 'CANCELLED'))
);

CREATE TABLE Payment (
    payment_id INT PRIMARY KEY,
    enrollment_id INT,
    amount DECIMAL(10,2) CHECK (amount >= 0),
    payment_date DATE,
    payment_status VARCHAR(20),
    FOREIGN KEY (enrollment_id) REFERENCES Enrollment(enrollment_id),
    CHECK (payment_status IN ('SUCCESS', 'PENDING', 'FAILED'))
);

-- 2. INSERT STUDENTS

INSERT INTO Student VALUES
(101, 'Arun', 'CSE', 'arun@gmail.com', '2025-06-10'),
(102, 'Priya', 'CSE', 'priya@gmail.com', '2025-06-12'),
(103, 'Rahul', 'ECE', 'rahul@gmail.com', '2025-06-15'),
(104, 'Divya', 'CSE', 'divya@gmail.com', '2025-06-18'),
(105, 'Karthik', 'IT', 'karthik@gmail.com', '2025-06-20'),
(106, 'Sneha', 'MECH', 'sneha@gmail.com', '2025-06-22'),
(107, 'Vijay', 'CSE', 'vijay@gmail.com', '2025-06-25'),
(108, 'Ananya', 'ECE', 'ananya@gmail.com', '2025-06-28'),
(109, 'Ajay', 'IT', 'ajay@gmail.com', '2025-07-01'),
(110, 'Meena', 'CSE', 'meena@gmail.com', '2025-07-05');
(111, 'Nithya', 'IT', 'nithya@gmail.com', '2025-07-10');SELECT * FROM EnrollmentDetails;

-- 3. INSERT COURSES

INSERT INTO Course VALUES
(201, 'Java Programming', 'Programming', 8000),
(202, 'Database Management', 'Database', 10000),
(203, 'Web Development', 'Development', 12000),
(204, 'Python Programming', 'Programming', 7500),
(205, 'Cloud Computing', 'Cloud', 18000);

-- 4. INSERT ENROLLMENTS

INSERT INTO Enrollment VALUES
(301, 101, 201, '2026-01-10', 'ENROLLED'),
(302, 101, 202, '2026-01-12', 'COMPLETED'),
(303, 102, 201, '2026-01-13', 'ENROLLED'),
(304, 102, 203, '2026-01-15', 'ENROLLED'),
(305, 103, 202, '2026-01-16', 'COMPLETED'),
(306, 104, 201, '2026-01-17', 'ENROLLED'),
(307, 104, 204, '2026-01-18', 'ENROLLED'),
(308, 105, 203, '2026-01-19', 'COMPLETED'),
(309, 105, 205, '2026-01-20', 'ENROLLED'),
(310, 106, 202, '2026-01-21', 'ENROLLED'),
(311, 107, 201, '2026-01-22', 'COMPLETED'),
(312, 108, 204, '2026-01-23', 'ENROLLED'),
(313, 109, 205, '2026-01-24', 'ENROLLED'),
(314, 110, 203, '2026-01-25', 'ENROLLED'),
(315, 110, 201, '2026-01-26', 'ENROLLED');

-- 5. INSERT PAYMENTS

INSERT INTO Payment VALUES
(401, 301, 8000, '2026-01-11', 'SUCCESS'),
(402, 302, 10000, '2026-01-13', 'SUCCESS'),
(403, 303, 8000, '2026-01-14', 'SUCCESS'),
(404, 304, 12000, '2026-01-16', 'PENDING'),
(405, 305, 10000, '2026-01-17', 'SUCCESS'),
(406, 306, 8000, '2026-01-18', 'SUCCESS'),
(407, 307, 7500, '2026-01-19', 'FAILED'),
(408, 308, 12000, '2026-01-20', 'SUCCESS'),
(409, 309, 18000, '2026-01-21', 'PENDING'),
(410, 310, 10000, '2026-01-22', 'SUCCESS'),
(411, 311, 8000, '2026-01-23', 'SUCCESS'),
(412, 312, 7500, '2026-01-24', 'SUCCESS'),
(413, 313, 18000, '2026-01-25', 'FAILED'),
(414, 314, 12000, '2026-01-26', 'SUCCESS'),
(415, 315, 8000, '2026-01-27', 'PENDING');

-- 6. VERIFY RECORD COUNTS

SELECT COUNT(*) FROM Student;
SELECT COUNT(*) FROM Course;
SELECT COUNT(*) FROM Enrollment;
SELECT COUNT(*) FROM Payment;

-- 7. FILTER STUDENTS BY DEPARTMENT

SELECT * FROM Student
WHERE department = 'CSE';

-- 8. COURSES WITH FEES BETWEEN 5000 AND 20000

SELECT * FROM Course
WHERE course_fee BETWEEN 5000 AND 20000;

-- 9. INNER JOIN: STUDENTS AND THEIR COURSES

SELECT s.student_name, c.course_name
FROM Student s
INNER JOIN Enrollment e ON s.student_id = e.student_id
INNER JOIN Course c ON e.course_id = c.course_id
ORDER BY s.student_name;

-- Students enrolled in multiple courses
SELECT s.student_name,
       COUNT(DISTINCT e.course_id) AS total_courses
FROM Student s
INNER JOIN Enrollment e
ON s.student_id = e.student_id
GROUP BY s.student_id, s.student_name
HAVING COUNT(DISTINCT e.course_id) > 1;

-- 10. LEFT JOIN: ALL STUDENTS

SELECT s.student_id, s.student_name, e.enrollment_id
FROM Student s
LEFT JOIN Enrollment e ON s.student_id = e.student_id;

-- 11. GROUP BY: COURSE-WISE ENROLLMENT COUNT

SELECT c.course_name, COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
LEFT JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name;

-- 12. HAVING: COURSES WITH MORE THAN 3 ENROLLMENTS

SELECT c.course_name, COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
INNER JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 3;

-- 13. TOTAL SUCCESSFUL PAYMENT REVENUE

SELECT SUM(amount) AS total_revenue
FROM Payment
WHERE payment_status = 'SUCCESS';

-- 14. CREATE VIEW

CREATE VIEW EnrollmentDetails AS
SELECT s.student_name, c.course_name, e.enrollment_date,
       e.status AS enrollment_status, p.amount, p.payment_status
FROM Student s
JOIN Enrollment e ON s.student_id = e.student_id
JOIN Course c ON e.course_id = c.course_id
LEFT JOIN Payment p ON e.enrollment_id = p.enrollment_id;

-- VIEW OUTPUT

SELECT * FROM EnrollmentDetails;

-- 15. CREATE INDEX

CREATE INDEX idx_enrollment_student
ON Enrollment(student_id);

-- 16. ROLLBACK DEMONSTRATION

START TRANSACTION;

UPDATE Student
SET student_name = 'Temporary Name'
WHERE student_id = 101;

ROLLBACK;

SELECT * FROM Student WHERE student_id = 101;

-- 17. COMMIT DEMONSTRATION

START TRANSACTION;

UPDATE Student
SET department = 'CSE'
WHERE student_id = 102;

COMMIT;

SELECT * FROM Student WHERE student_id = 102;

-- 18. FIND PENDING OR FAILED PAYMENTS

SELECT s.student_name, c.course_name,
       p.payment_status, p.amount
FROM Student s
JOIN Enrollment e ON s.student_id = e.student_id
JOIN Course c ON e.course_id = c.course_id
JOIN Payment p ON e.enrollment_id = p.enrollment_id
WHERE p.payment_status IN ('PENDING', 'FAILED');
