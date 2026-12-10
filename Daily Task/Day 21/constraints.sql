
USE farmers_crop_marketplace;

-- ==========================================
-- DAY 21: VIEWS, INDEXING & CONSTRAINTS
-- ==========================================

-- 1. ADD BUSINESS RULE CONSTRAINTS

-- Crop status validation
ALTER TABLE crop
ADD CONSTRAINT chk_crop_status
CHECK (Status IN ('AVAILABLE', 'SOLD', 'UNAVAILABLE'));

-- Order status validation
ALTER TABLE orders
ADD CONSTRAINT chk_order_status
CHECK (
    OrderStatus IN (
        'PENDING',
        'CONFIRMED',
        'SHIPPED',
        'DELIVERED',
        'CANCELLED'
    )
);

-- 2. TEST CONSTRAINTS WITH INVALID INSERTS
-- Run each INSERT separately in PowerShell.
-- Each one should be rejected.

-- Test 1: Invalid crop status
INSERT INTO crop
(FarmerID, CropName, QuantityAvailable, UnitPrice, Status)
VALUES (1, 'Test Crop', 10, 50, 'INVALID');

-- Test 2: Invalid order status
INSERT INTO orders
(BuyerID, CropID, QuantityOrdered, OrderDate, OrderStatus)
VALUES (1, 1, 5, CURRENT_DATE, 'INVALID');

-- Test 3: Duplicate farmer phone
INSERT INTO farmer
(FarmerName, Phone, Location)
VALUES (
    'Test Duplicate',
    (SELECT Phone FROM (SELECT Phone FROM farmer LIMIT 1) AS t),
    'Test Location'
);

-- Test 4: Negative crop quantity
INSERT INTO crop
(FarmerID, CropName, QuantityAvailable, UnitPrice)
VALUES (1, 'Negative Crop', -10, 50);

-- Test 5: Zero order quantity
INSERT INTO orders
(BuyerID, CropID, QuantityOrdered, OrderDate)
VALUES (1, 1, 0, CURRENT_DATE);

-- Test 6: Invalid farmer foreign key
INSERT INTO crop
(FarmerID, CropName, QuantityAvailable, UnitPrice)
VALUES (99999, 'Invalid Farmer Crop', 10, 50);

-- 3. CREATE REPORTING VIEW

CREATE OR REPLACE VIEW vw_farmer_order_report AS
SELECT
    f.FarmerID,
    f.FarmerName,
    c.CropName,
    c.QuantityAvailable,
    c.UnitPrice,
    o.OrderID,
    b.BuyerName,
    o.QuantityOrdered,
    o.OrderDate,
    o.OrderStatus
FROM farmer f
LEFT JOIN crop c
    ON f.FarmerID = c.FarmerID
LEFT JOIN orders o
    ON c.CropID = o.CropID
LEFT JOIN buyer b
    ON o.BuyerID = b.BuyerID;

-- 4. VERIFY REPORTING VIEW

SELECT * FROM vw_farmer_order_report;

-- 5. VERIFY TABLE CONSTRAINTS

SHOW CREATE TABLE farmer;
SHOW CREATE TABLE buyer;
SHOW CREATE TABLE crop;
SHOW CREATE TABLE orders;

-- 6. VERIFY EXISTING INDEXES

SHOW INDEX FROM crop;
SHOW INDEX FROM orders;

-- 7. CASCADE DELETE TEST
-- Tested separately using temporary demo tables.
-- Deleting a parent automatically deletes its child records.

-- 8. REPORTING VIEW
SELECT * FROM vw_farmer_order_report;

-- 9. FINAL INDEX VERIFICATION
SHOW INDEX FROM crop;
SHOW INDEX FROM orders;
