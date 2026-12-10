
USE farmers_crop_marketplace;

-- ==========================================
-- DAY 21: EXPLAIN BEFORE AND AFTER INDEXING
-- ==========================================

-- QUERY 1: Crop search by FarmerID and Status

-- BEFORE INDEX (run before creating idx_crop_farmer_status)
EXPLAIN
SELECT *
FROM crop IGNORE INDEX (idx_crop_farmer_status)
WHERE FarmerID = 1
AND Status = 'AVAILABLE';

-- AFTER INDEX
EXPLAIN
SELECT *
FROM crop FORCE INDEX (idx_crop_farmer_status)
WHERE FarmerID = 1
AND Status = 'AVAILABLE';


-- QUERY 2: Orders search by BuyerID and OrderDate

-- BEFORE INDEX (run before creating idx_orders_buyer_date)
EXPLAIN
SELECT *
FROM orders IGNORE INDEX (idx_orders_buyer_date)
WHERE BuyerID = 1
AND OrderDate >= '2026-12-01';

-- AFTER INDEX
EXPLAIN
SELECT *
FROM orders FORCE INDEX (idx_orders_buyer_date)
WHERE BuyerID = 1
AND OrderDate >= '2026-12-01';
