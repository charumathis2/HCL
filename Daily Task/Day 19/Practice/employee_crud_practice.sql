-- DAY 19: EMPLOYEE CRUD PRACTICE
-- MySQL 8.0

CREATE DATABASE IF NOT EXISTS employee_crud_practice;
USE employee_crud_practice;

DROP TABLE IF EXISTS Employees;
DROP TABLE IF EXISTS Departments;

-- 1. CREATE TABLES (DDL)

CREATE TABLE Departments (
    DeptID INT PRIMARY KEY,
    DeptName VARCHAR(50) NOT NULL
);

CREATE TABLE Employees (
    EmpID INT PRIMARY KEY,
    EmpName VARCHAR(100) NOT NULL,
    Age INT,
    Salary DECIMAL(10,2),
    JoinDate DATE,
    DeptID INT,
    IsActive BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (DeptID) REFERENCES Departments(DeptID)
);

-- 2. INSERT DEPARTMENTS

INSERT INTO Departments VALUES
(1, 'IT'),
(2, 'HR'),
(3, 'Finance'),
(4, 'Marketing'),
(5, 'Sales');

-- 3. INSERT 30 EMPLOYEES (DML)

INSERT INTO Employees
(EmpID, EmpName, Age, Salary, JoinDate, DeptID, IsActive)
VALUES
(1, 'Arun', 24, 45000, '2024-01-10', 1, TRUE),
(2, 'Anitha', 26, 55000, '2023-03-15', 2, TRUE),
(3, 'Bala', 29, 60000, '2022-06-20', 1, TRUE),
(4, 'Charan', 31, 75000, '2021-02-11', 3, TRUE),
(5, 'Divya', 25, 40000, '2024-04-12', 4, TRUE),
(6, 'Aakash', 28, 65000, '2022-08-01', 1, TRUE),
(7, 'Deepa', 27, 50000, '2023-05-17', 2, TRUE),
(8, 'Ezhil', 30, 70000, '2021-09-23', 3, TRUE),
(9, 'Farhan', 23, 35000, '2025-01-05', 5, TRUE),
(10, 'Gokul', 32, 80000, '2020-11-10', 1, TRUE),
(11, 'Hari', 26, 42000, '2023-07-19', 5, TRUE),
(12, 'Isha', 24, 38000, '2024-02-21', 4, TRUE),
(13, 'Ajay', 29, 58000, '2022-12-12', 1, TRUE),
(14, 'Kavya', 28, 62000, '2022-03-30', 2, TRUE),
(15, 'Manoj', 33, 90000, '2019-06-15', 3, TRUE),
(16, 'Nisha', 25, 47000, '2024-08-14', 4, TRUE),
(17, 'Omkar', 27, 52000, '2023-10-09', 5, TRUE),
(18, 'Priya', 30, 68000, '2021-04-25', 1, TRUE),
(19, 'Rahul', 26, 56000, '2023-02-18', 2, TRUE),
(20, 'Sneha', 29, 72000, '2022-07-07', 3, TRUE),
(21, 'Tarun', 24, 39000, '2024-09-01', 5, TRUE),
(22, 'Uma', 31, 61000, '2021-12-05', 4, TRUE),
(23, 'Vijay', 28, 75000, '2022-05-22', 1, TRUE),
(24, 'Asha', 27, 49000, '2023-06-16', 2, TRUE),
(25, 'Yamini', 25, 43000, '2024-03-11', 4, TRUE),
(26, 'Zara', 32, 85000, '2020-08-19', 3, TRUE),
(27, 'Akash', 23, 36000, '2025-02-01', 5, TRUE),
(28, 'Kiran', 30, 67000, '2021-10-10', 1, TRUE),
(29, 'Maya', 26, 54000, '2023-09-13', 2, TRUE),
(30, 'Ajith', 29, 59000, '2022-11-28', 5, TRUE);

-- 4. VERIFY INSERTED RECORDS

SELECT COUNT(*) AS TotalEmployees FROM Employees;
SELECT * FROM Departments;
SELECT * FROM Employees;

-- 5. 12 FILTERING AND SORTING QUESTIONS

-- Q1. Find employees earning between 40000 and 60000.
SELECT * FROM Employees
WHERE Salary BETWEEN 40000 AND 60000;

-- Q2. Find employees whose names start with A.
SELECT * FROM Employees
WHERE EmpName LIKE 'A%';

-- Q3. Find employees working in IT, HR or Finance.
SELECT * FROM Employees
WHERE DeptID IN (1, 2, 3);

-- Q4. Find employees older than 27.
SELECT * FROM Employees
WHERE Age > 27;

-- Q5. Display employees with salary above 60000.
SELECT * FROM Employees
WHERE Salary > 60000;

-- Q6. Sort employees by salary in descending order.
SELECT * FROM Employees
ORDER BY Salary DESC;

-- Q7. Display the top 5 highest-paid employees.
SELECT * FROM Employees
ORDER BY Salary DESC
LIMIT 5;

-- Q8. Find employees who joined between 2022 and 2024.
SELECT * FROM Employees
WHERE JoinDate BETWEEN '2022-01-01' AND '2024-12-31';

-- Q9. Find employees whose names contain 'a'.
SELECT * FROM Employees
WHERE EmpName LIKE '%a%';

-- Q10. Find employees who are not in the Sales department.
SELECT * FROM Employees
WHERE DeptID NOT IN (5);

-- Q11. Find employees whose age is between 25 and 30.
SELECT * FROM Employees
WHERE Age BETWEEN 25 AND 30;

-- Q12. Display the first 10 employees in alphabetical order.
SELECT * FROM Employees
ORDER BY EmpName ASC
LIMIT 10;

-- 6. JOIN EMPLOYEES WITH DEPARTMENTS

SELECT
    e.EmpID,
    e.EmpName,
    e.Salary,
    d.DeptName
FROM Employees e
JOIN Departments d
ON e.DeptID = d.DeptID;

-- 7. SAFE UPDATE USING TRANSACTION

START TRANSACTION;

UPDATE Employees
SET Salary = Salary + 2000
WHERE EmpID = 1;

SELECT * FROM Employees WHERE EmpID = 1;

-- COMMIT to save or ROLLBACK to undo.
ROLLBACK;

-- Verify rollback
SELECT * FROM Employees WHERE EmpID = 1;

-- 8. SAFE DELETE USING TRANSACTION

START TRANSACTION;

DELETE FROM Employees
WHERE EmpID = 30;

SELECT * FROM Employees WHERE EmpID = 30;

-- Undo the delete
ROLLBACK;

-- Verify record restored
SELECT * FROM Employees WHERE EmpID = 30;

-- 9. FINAL RECORD COUNT

SELECT COUNT(*) AS TotalEmployees FROM Employees;