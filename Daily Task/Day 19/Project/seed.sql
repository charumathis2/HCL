-- DAY 19: SEED DATA
-- Project: Farmers' Crop Marketplace
-- 20 records per table (80 records total)

USE farmers_crop_marketplace;

-- 1. INSERT 20 FARMERS
INSERT INTO Farmer (FarmerID, FarmerName, Phone, Location, Email) VALUES
(1, 'Ravi Kumar', '9000000001', 'Palakkad', 'ravi@gmail.com'),
(2, 'Suresh', '9000000002', 'Coimbatore', 'suresh@gmail.com'),
(3, 'Arun Kumar', '9000000003', 'Erode', 'arun@gmail.com'),
(4, 'Priya', '9000000004', 'Salem', 'priya@gmail.com'),
(5, 'Manoj', '9000000005', 'Thanjavur', 'manoj@gmail.com'),
(6, 'Karthik', '9000000006', 'Madurai', 'karthik@gmail.com'),
(7, 'Lakshmi', '9000000007', 'Tiruppur', 'lakshmi@gmail.com'),
(8, 'Vijay', '9000000008', 'Namakkal', 'vijay@gmail.com'),
(9, 'Divya', '9000000009', 'Trichy', 'divya@gmail.com'),
(10, 'Ramesh', '9000000010', 'Dindigul', 'ramesh@gmail.com'),
(11, 'Anitha', '9000000011', 'Palakkad', 'anitha@gmail.com'),
(12, 'Ganesh', '9000000012', 'Pollachi', 'ganesh@gmail.com'),
(13, 'Meena', '9000000013', 'Karur', 'meena@gmail.com'),
(14, 'Senthil', '9000000014', 'Salem', 'senthil@gmail.com'),
(15, 'Kavitha', '9000000015', 'Erode', 'kavitha@gmail.com'),
(16, 'Prakash', '9000000016', 'Madurai', 'prakash@gmail.com'),
(17, 'Deepa', '9000000017', 'Theni', 'deepa@gmail.com'),
(18, 'Mohan', '9000000018', 'Tiruppur', 'mohan@gmail.com'),
(19, 'Geetha', '9000000019', 'Trichy', 'geetha@gmail.com'),
(20, 'Bala', '9000000020', 'Thanjavur', 'bala@gmail.com');

-- 2. INSERT 20 BUYERS
INSERT INTO Buyer (BuyerID, BuyerName, Phone, Address, Email) VALUES
(1, 'Ajay', '9100000001', 'Chennai', 'ajay@gmail.com'),
(2, 'Meena', '9100000002', 'Erode', 'meena.b@gmail.com'),
(3, 'Rahul', '9100000003', 'Coimbatore', 'rahul@gmail.com'),
(4, 'Nisha', '9100000004', 'Salem', 'nisha@gmail.com'),
(5, 'Kiran', '9100000005', 'Madurai', 'kiran@gmail.com'),
(6, 'Sneha', '9100000006', 'Trichy', 'sneha@gmail.com'),
(7, 'Vimal', '9100000007', 'Chennai', 'vimal@gmail.com'),
(8, 'Asha', '9100000008', 'Palakkad', 'asha@gmail.com'),
(9, 'Hari', '9100000009', 'Erode', 'hari@gmail.com'),
(10, 'Pooja', '9100000010', 'Tiruppur', 'pooja@gmail.com'),
(11, 'Surya', '9100000011', 'Salem', 'surya@gmail.com'),
(12, 'Anu', '9100000012', 'Dindigul', 'anu@gmail.com'),
(13, 'Naveen', '9100000013', 'Thanjavur', 'naveen@gmail.com'),
(14, 'Swetha', '9100000014', 'Madurai', 'swetha@gmail.com'),
(15, 'Rohit', '9100000015', 'Coimbatore', 'rohit@gmail.com'),
(16, 'Isha', '9100000016', 'Karur', 'isha@gmail.com'),
(17, 'Gokul', '9100000017', 'Namakkal', 'gokul@gmail.com'),
(18, 'Priyanka', '9100000018', 'Chennai', 'priyanka@gmail.com'),
(19, 'Dinesh', '9100000019', 'Trichy', 'dinesh@gmail.com'),
(20, 'Varsha', '9100000020', 'Pollachi', 'varsha@gmail.com');

-- 3. INSERT 20 CROPS
INSERT INTO Crop
(CropID, FarmerID, CropName, QuantityAvailable, UnitPrice, HarvestDate, Status)
VALUES
(1, 1, 'Rice', 500, 35, '2026-11-20', 'AVAILABLE'),
(2, 2, 'Coconut', 200, 25, '2026-11-21', 'AVAILABLE'),
(3, 3, 'Tomato', 150, 30, '2026-11-22', 'AVAILABLE'),
(4, 4, 'Onion', 300, 40, '2026-11-23', 'AVAILABLE'),
(5, 5, 'Wheat', 400, 32, '2026-11-24', 'AVAILABLE'),
(6, 6, 'Potato', 250, 28, '2026-11-25', 'AVAILABLE'),
(7, 7, 'Carrot', 180, 45, '2026-11-26', 'AVAILABLE'),
(8, 8, 'Banana', 350, 20, '2026-11-27', 'AVAILABLE'),
(9, 9, 'Mango', 220, 60, '2026-11-28', 'AVAILABLE'),
(10, 10, 'Groundnut', 500, 55, '2026-11-29', 'AVAILABLE'),
(11, 11, 'Sugarcane', 600, 15, '2026-11-20', 'AVAILABLE'),
(12, 12, 'Turmeric', 160, 90, '2026-11-21', 'AVAILABLE'),
(13, 13, 'Chilli', 140, 100, '2026-11-22', 'AVAILABLE'),
(14, 14, 'Garlic', 190, 80, '2026-11-23', 'AVAILABLE'),
(15, 15, 'Ginger', 120, 75, '2026-11-24', 'AVAILABLE'),
(16, 16, 'Papaya', 210, 35, '2026-11-25', 'AVAILABLE'),
(17, 17, 'Guava', 170, 40, '2026-11-26', 'AVAILABLE'),
(18, 18, 'Beans', 130, 50, '2026-11-27', 'AVAILABLE'),
(19, 19, 'Brinjal', 240, 25, '2026-11-28', 'AVAILABLE'),
(20, 20, 'Maize', 450, 22, '2026-11-29', 'AVAILABLE');

-- 4. INSERT 20 ORDERS
INSERT INTO Orders
(OrderID, BuyerID, CropID, QuantityOrdered, OrderDate, OrderStatus)
VALUES
(1, 1, 1, 50, '2026-12-01', 'PENDING'),
(2, 2, 2, 20, '2026-12-01', 'CONFIRMED'),
(3, 3, 3, 30, '2026-12-01', 'SHIPPED'),
(4, 4, 4, 40, '2026-12-02', 'DELIVERED'),
(5, 5, 5, 25, '2026-12-02', 'PENDING'),
(6, 6, 6, 35, '2026-12-02', 'CONFIRMED'),
(7, 7, 7, 15, '2026-12-03', 'SHIPPED'),
(8, 8, 8, 60, '2026-12-03', 'DELIVERED'),
(9, 9, 9, 20, '2026-12-03', 'PENDING'),
(10, 10, 10, 45, '2026-12-03', 'CONFIRMED'),
(11, 11, 11, 70, '2026-12-04', 'SHIPPED'),
(12, 12, 12, 10, '2026-12-04', 'DELIVERED'),
(13, 13, 13, 15, '2026-12-04', 'PENDING'),
(14, 14, 14, 25, '2026-12-04', 'CONFIRMED'),
(15, 15, 15, 30, '2026-12-05', 'SHIPPED'),
(16, 16, 16, 40, '2026-12-05', 'DELIVERED'),
(17, 17, 17, 20, '2026-12-05', 'PENDING'),
(18, 18, 18, 25, '2026-12-06', 'CONFIRMED'),
(19, 19, 19, 35, '2026-12-06', 'SHIPPED'),
(20, 20, 20, 50, '2026-12-06', 'DELIVERED');

-- VERIFY RECORD COUNTS
SELECT 'Farmer' AS TableName, COUNT(*) AS TotalRecords FROM Farmer
UNION ALL
SELECT 'Buyer', COUNT(*) FROM Buyer
UNION ALL
SELECT 'Crop', COUNT(*) FROM Crop
UNION ALL
SELECT 'Orders', COUNT(*) FROM Orders;