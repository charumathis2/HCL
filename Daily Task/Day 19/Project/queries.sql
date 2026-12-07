
-- DAY 19 PROJECT: CRUD OPERATIONS AND FILTERING
-- Project: Farmers Crop Marketplace

USE farmers_crop_marketplace;

-- =========================================
-- 1. SELECT ALL RECORDS
-- =========================================

SELECT * FROM Farmer;
SELECT * FROM Buyer;
SELECT * FROM Crop;
SELECT * FROM Orders;


-- =========================================
-- 2. WHERE CONDITION
-- =========================================

-- Find farmers from Palakkad
SELECT * FROM Farmer
WHERE Location LIKE '%Palakkad%';


-- =========================================
-- 3. IN OPERATOR
-- =========================================

-- Find crops with selected IDs
SELECT * FROM Crop
WHERE CropID IN (1, 2, 3, 4, 5);


-- =========================================
-- 4. BETWEEN OPERATOR
-- =========================================

-- Find crops with prices between 20 and 100
SELECT * FROM Crop
WHERE UnitPrice BETWEEN 20 AND 100;


-- =========================================
-- 5. LIKE OPERATOR
-- =========================================

-- Find farmers whose names start with A
SELECT * FROM Farmer
WHERE FarmerName LIKE 'A%';


-- =========================================
-- 6. IS NULL OPERATOR
-- =========================================

-- Find farmers whose email is NULL
SELECT * FROM Farmer
WHERE Email IS NULL;


-- =========================================
-- 7. ORDER BY
-- =========================================

-- Display crops from highest to lowest price
SELECT * FROM Crop
ORDER BY UnitPrice DESC;


-- =========================================
-- 8. LIMIT
-- =========================================

-- Display the five most expensive crops
SELECT * FROM Crop
ORDER BY UnitPrice DESC
LIMIT 5;


-- =========================================
-- 9. INNER JOIN
-- =========================================

-- Display order details with buyer and crop names
SELECT
    O.OrderID,
    B.BuyerName,
    C.CropName,
    O.QuantityOrdered,
    O.OrderDate,
    O.OrderStatus
FROM Orders O
INNER JOIN Buyer B ON O.BuyerID = B.BuyerID
INNER JOIN Crop C ON O.CropID = C.CropID;


-- =========================================
-- 10. CREATE AND INSERT
-- =========================================

-- Insert a new farmer
INSERT INTO Farmer
(FarmerName, Phone, Location, Email)
VALUES
('Test Farmer', '9000000099', 'Palakkad', 'testfarmer@example.com');

-- Verify insertion
SELECT * FROM Farmer
WHERE Phone = '9000000099';


-- =========================================
-- 11. UPDATE USING TRANSACTION
-- =========================================

START TRANSACTION;

UPDATE Crop
SET UnitPrice = UnitPrice + 5
WHERE CropID = 1;

-- Verify the update
SELECT * FROM Crop
WHERE CropID = 1;

-- Undo the update
ROLLBACK;

-- Verify original value
SELECT * FROM Crop
WHERE CropID = 1;


-- =========================================
-- 12. DELETE USING TRANSACTION
-- =========================================

START TRANSACTION;

DELETE FROM Farmer
WHERE Phone = '9000000099';

-- Verify deletion
SELECT * FROM Farmer
WHERE Phone = '9000000099';

-- Undo the deletion
ROLLBACK;

-- Verify that the farmer exists again
SELECT * FROM Farmer
WHERE Phone = '9000000099';


-- =========================================
-- 13. FINAL RECORD COUNTS
-- =========================================

SELECT 'Farmer' AS TableName, COUNT(*) AS TotalRecords
FROM Farmer
UNION ALL
SELECT 'Buyer', COUNT(*) FROM Buyer
UNION ALL
SELECT 'Crop', COUNT(*) FROM Crop
UNION ALL
SELECT 'Orders', COUNT(*) FROM Orders;
