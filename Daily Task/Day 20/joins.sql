
CREATE DATABASE IF NOT EXISTS Day20DB;
USE Day20DB;
DROP TABLE IF EXISTS Orders;
DROP TABLE IF EXISTS Products;
DROP TABLE IF EXISTS Suppliers;
DROP TABLE IF EXISTS Employees;
DROP TABLE IF EXISTS Customers;

-- 1. Create Customers table
CREATE TABLE Customers (
    customer_id INT PRIMARY KEY,
    customer_name VARCHAR(50),
    city VARCHAR(50)
);

-- 2. Create Orders table
CREATE TABLE Orders (
    order_id INT PRIMARY KEY,
    customer_id INT,
    order_amount DECIMAL(10,2),
    FOREIGN KEY (customer_id) REFERENCES Customers(customer_id)
);

-- 3. Create Products table
CREATE TABLE Products (
    product_id INT PRIMARY KEY,
    product_name VARCHAR(50),
    category VARCHAR(50),
    price DECIMAL(10,2),
    supplier_id INT
);

-- 4. Create Suppliers table
CREATE TABLE Suppliers (
    supplier_id INT PRIMARY KEY,
    supplier_name VARCHAR(50)
);

-- 5. Create Employees table
CREATE TABLE Employees (
    employee_id INT PRIMARY KEY,
    employee_name VARCHAR(50),
    manager_id INT
);

-- Insert Customers
INSERT INTO Customers VALUES
(1, 'Arun', 'Chennai'),
(2, 'Priya', 'Coimbatore'),
(3, 'Rahul', 'Bangalore'),
(4, 'Divya', 'Chennai'),
(5, 'Karthik', 'Salem');

-- Insert Orders
INSERT INTO Orders VALUES
(101, 1, 5000),
(102, 2, 8000),
(103, 1, 3000),
(104, 3, 12000),
(105, 4, 6000);

-- Insert Suppliers
INSERT INTO Suppliers VALUES
(1, 'ABC Traders'),
(2, 'Fresh Supplies'),
(3, 'Global Products'),
(4, 'New Suppliers');

-- Insert Products
INSERT INTO Products VALUES
(201, 'Laptop', 'Electronics', 50000, 1),
(202, 'Mobile', 'Electronics', 20000, 2),
(203, 'Chair', 'Furniture', 5000, 1),
(204, 'Table', 'Furniture', 8000, 3),
(205, 'Notebook', 'Stationery', 100, NULL),
(206, 'Pen', 'Stationery', 20, 2);

-- Insert Employees
INSERT INTO Employees VALUES
(1, 'Manager A', NULL),
(2, 'Employee B', 1),
(3, 'Employee C', 1),
(4, 'Manager D', NULL),
(5, 'Employee E', 4);

-- Verify tables
SELECT * FROM Customers;
SELECT * FROM Orders;
SELECT * FROM Products;
SELECT * FROM Suppliers;
SELECT * FROM Employees;


-- ==========================================
-- DAY 20: JOINS AND AGGREGATIONS
-- 10 BUSINESS REPORTING QUESTIONS
-- ==========================================

-- 1. Display customers with their orders
SELECT
    c.customer_name,
    o.order_id,
    o.order_amount
FROM Customers c
INNER JOIN Orders o
ON c.customer_id = o.customer_id;


-- 2. Find customers who have never placed an order
SELECT
    c.customer_id,
    c.customer_name
FROM Customers c
LEFT JOIN Orders o
ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL;


-- 3. Display all customers and their orders
SELECT
    c.customer_name,
    o.order_id,
    o.order_amount
FROM Customers c
LEFT JOIN Orders o
ON c.customer_id = o.customer_id;


-- 4. Display all orders with customer details
SELECT
    c.customer_name,
    o.order_id,
    o.order_amount
FROM Customers c
RIGHT JOIN Orders o
ON c.customer_id = o.customer_id;


-- 5. Calculate total revenue per customer
SELECT
    c.customer_name,
    COALESCE(SUM(o.order_amount), 0) AS total_revenue
FROM Customers c
LEFT JOIN Orders o
ON c.customer_id = o.customer_id
GROUP BY c.customer_id, c.customer_name;


-- 6. Calculate revenue per product category
SELECT
    p.category,
    SUM(p.price * oi.quantity) AS category_revenue
FROM Products p
JOIN (
    SELECT 201 AS product_id, 2 AS quantity
    UNION ALL SELECT 202, 3
    UNION ALL SELECT 203, 4
    UNION ALL SELECT 204, 2
    UNION ALL SELECT 205, 10
    UNION ALL SELECT 206, 20
) oi
ON p.product_id = oi.product_id
GROUP BY p.category;


-- 7. Find categories with average product price greater than 5000
SELECT
    category,
    AVG(price) AS average_price
FROM Products
GROUP BY category
HAVING AVG(price) > 5000;


-- 8. Display employee and their manager names (SELF JOIN)
SELECT
    e.employee_name AS employee,
    m.employee_name AS manager
FROM Employees e
LEFT JOIN Employees m
ON e.manager_id = m.employee_id;


-- 9. Display the complete list of products and suppliers
SELECT
    p.product_name,
    s.supplier_name
FROM Products p
LEFT JOIN Suppliers s
ON p.supplier_id = s.supplier_id

UNION

SELECT
    p.product_name,
    s.supplier_name
FROM Products p
RIGHT JOIN Suppliers s
ON p.supplier_id = s.supplier_id;


-- 10. Count orders and calculate average order amount
SELECT
    COUNT(*) AS total_orders,
    COUNT(customer_id) AS orders_with_customer,
    SUM(order_amount) AS total_revenue,
    AVG(order_amount) AS average_order_amount
FROM Orders;

