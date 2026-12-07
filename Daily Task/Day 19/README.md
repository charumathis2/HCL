# Day 19 – CRUD Operations and Filtering

## Objective
To understand and practise CRUD operations, SQL data types, filtering, sorting, and safe database modifications using MySQL.

## Topics Covered
- CREATE, INSERT, UPDATE and DELETE operations
- DDL vs DML
- SQL data types: INT, VARCHAR, DECIMAL, DATE, DATETIME and BOOLEAN
- Multi-row INSERT statements
- WHERE, IN, BETWEEN and LIKE operators
- IS NULL condition
- ORDER BY and LIMIT
- INNER JOIN
- Transactions using START TRANSACTION, ROLLBACK
- Safe UPDATE and DELETE operations using WHERE

## Folder Structure

```text
Day 19/
│
├── README.md
│
├── Practice/
│   └── employee_crud_practice.sql
│
└── Project/
    ├── schema.sql
    ├── seed.sql
    └── queries.sql
```

## Practice – Employee Database

Created an employee database with:
- Employees table
- Departments table
- 30 employee records
- 5 department records

Practised filtering, sorting, limiting results, joining tables, and safe UPDATE and DELETE operations.

## Project – Farmers Crop Marketplace

Used the existing Farmers Crop Marketplace database.

### Tables
1. Farmer
2. Buyer
3. Crop
4. Orders

### Project Operations
- Created database tables with primary and foreign keys.
- Inserted 20 records into each main table.
- Retrieved records using SELECT.
- Applied WHERE, IN, BETWEEN, LIKE and IS NULL.
- Sorted and limited query results.
- Used INNER JOIN to retrieve order details.
- Practised INSERT, UPDATE and DELETE.
- Used transactions and ROLLBACK to protect existing records.

## Files Submitted
- `Practice/employee_crud_practice.sql`
- `Project/schema.sql`
- `Project/seed.sql`
- `Project/queries.sql`

## Tools Used
- MySQL 8.0.44
- My