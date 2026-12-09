
USE farmers_crop_marketplace;

-- REPORT 1: Total orders received by each farmer
SELECT
    f.FarmerID,
    f.FarmerName,
    COUNT(o.OrderID) AS TotalOrders
FROM farmer f
LEFT JOIN crop c ON f.FarmerID = c.FarmerID
LEFT JOIN orders o ON c.CropID = o.CropID
GROUP BY f.FarmerID, f.FarmerName;

-- REPORT 2: Total quantity purchased by each buyer
SELECT
    b.BuyerID,
    b.BuyerName,
    COALESCE(SUM(o.QuantityOrdered), 0) AS TotalQuantityPurchased
FROM buyer b
LEFT JOIN orders o ON b.BuyerID = o.BuyerID
GROUP BY b.BuyerID, b.BuyerName;

-- REPORT 3: Total available crop quantity per farmer
SELECT
    f.FarmerID,
    f.FarmerName,
    COALESCE(SUM(c.QuantityAvailable), 0) AS TotalCropQuantity
FROM farmer f
LEFT JOIN crop c ON f.FarmerID = c.FarmerID
GROUP BY f.FarmerID, f.FarmerName;

-- REPORT 4: Farmers having more than 100 units of available crops
SELECT
    f.FarmerID,
    f.FarmerName,
    SUM(c.QuantityAvailable) AS TotalCropQuantity
FROM farmer f
INNER JOIN crop c ON f.FarmerID = c.FarmerID
GROUP BY f.FarmerID, f.FarmerName
HAVING SUM(c.QuantityAvailable) > 100;

-- REPORT 5: Complete order details with farmer and buyer information
SELECT
    o.OrderID,
    f.FarmerName,
    b.BuyerName,
    c.CropName,
    o.QuantityOrdered,
    o.OrderDate,
    o.OrderStatus
FROM orders o
INNER JOIN crop c ON o.CropID = c.CropID
INNER JOIN farmer f ON c.FarmerID = f.FarmerID
INNER JOIN buyer b ON o.BuyerID = b.BuyerID
ORDER BY o.OrderDate DESC;
