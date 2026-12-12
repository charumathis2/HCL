-- DAY 23: AI SQL VALIDATION

CREATE DATABASE day23_ai_validation;

USE day23_ai_validation;

CREATE TABLE Students (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(50),
    department VARCHAR(20)
);

CREATE TABLE Courses (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(50)
);

CREATE TABLE Enrollments (
    enrollment_id INT PRIMARY KEY,
    student_id INT,
    course_id INT,
    marks INT,
    FOREIGN KEY (student_id) REFERENCES Students(student_id),
    FOREIGN KEY (course_id) REFERENCES Courses(course_id)
);

-- Insert test data

INSERT INTO Students VALUES
(1, 'Arun', 'CSE'),
(2, 'Bala', 'IT'),
(3, 'Charan', 'CSE'),
(4, 'Divya', 'IT'),
(5, 'Esha', 'ECE');

INSERT INTO Courses VALUES
(101, 'Java'),
(102, 'SQL'),
(103, 'Python');

INSERT INTO Enrollments VALUES
(1, 1, 101, 85),
(2, 2, 101, 70),
(3, 3, 102, 92),
(4, 4, 102, 88),
(5, 1, 103, 90);

-- Check inserted data

SELECT * FROM Students;
SELECT * FROM Courses;
SELECT * FROM Enrollments;
