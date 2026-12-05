# Day 18 – Relational Database Concepts

## Objective
Understand relational database concepts, table relationships, keys, normalization (1NF–3NF), and the differences between RDBMS and NoSQL.

## 1. Normalisation Workshop

Performed normalization of a flat `college_registrations` table into Third Normal Form (3NF).

Topics covered:
- First Normal Form (1NF): Atomic values and elimination of repeating groups.
- Second Normal Form (2NF): Removal of partial dependencies.
- Third Normal Form (3NF): Removal of transitive dependencies.
- Data anomalies: Insertion, update and deletion anomalies.

Final normalized tables:
- STUDENT
- FACULTY
- COURSE
- REGISTRATION

## 2. Project ER Diagram

Designed the database structure for the Farmers' Crop Marketplace.

Core entities:
- FARMER
- BUYER
- CROP
- ORDERS

Relationships:
- FARMER to CROP – One-to-Many (1:N)
- BUYER to ORDERS – One-to-Many (1:N)
- CROP to ORDERS – One-to-Many (1:N)

Primary keys and foreign keys were defined to maintain data integrity.

## 3. SQL Implementation

Implemented the Farmers' Crop Marketplace database using MySQL 8.0.44.

Operations performed:
- Database and table creation.
- Primary key and foreign key constraints.
- Sample data insertion.
- SELECT queries to retrieve table records.
- JOIN query to retrieve related farmer, buyer, crop and order details.

## 4. RDBMS vs NoSQL

Studied the differences between relational and non-relational databases, their structures, features and practical use cases.

## 5. Files Included

| File | Description |
|---|---|
| NORMALISATION_WORKSHEET.md | Step-by-step normalization to 3NF |
| PROJECT_ER_DIAGRAM.md | Project entities and relationships |
| farmers_crop_marketplace.sql | SQL database creation and sample queries |
| SQL_OUTPUT.txt | Actual SQL terminal execution output |
| ER_DIAGRAM_AND_SQL_OUTPUT.md | Combined ER diagram and SQL output |
| README.md | Assignment overview and documentation |

## Conclusion

Completed the relational database concepts task by normalizing a college registration dataset, designing a project ER diagram, and implementing and testing a relational database using MySQL.