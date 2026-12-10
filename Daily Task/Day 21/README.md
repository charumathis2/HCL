# Day 21 – Views, Indexing & Constraints

## Topics Covered
- Primary Key and Foreign Key constraints
- UNIQUE, NOT NULL, DEFAULT and CHECK constraints
- Foreign key relationships
- ON DELETE CASCADE
- Composite indexes
- EXPLAIN query execution plans
- SQL views for reporting

## Project Implementation
Database: `farmers_crop_marketplace`

### Constraints
- Added CHECK constraints for crop status and order status.
- Tested invalid status values.
- Verified existing quantity and price constraints.
- Tested duplicate phone numbers and invalid foreign keys.

### Indexes Created
1. `idx_crop_farmer_status` – Crop table (FarmerID, Status)
2. `idx_orders_buyer_date` – Orders table (BuyerID, OrderDate)

### Query Analysis
Used EXPLAIN with IGNORE INDEX and FORCE INDEX to compare query execution plans.

### Reporting View
Created `vw_farmer_order_report` to combine farmer, crop, order and buyer details.

### Cascade Delete
Tested ON DELETE CASCADE using temporary parent and child demo tables.

## Files
- `constraints.sql`
- `EXPLAIN.sql`
- `Screenshots/`

