-- Day 18: Relational Database Concepts
-- Project: Farmers' Crop Marketplace
-- Database Design in 3NF

CREATE DATABASE farmers_crop_marketplace;

USE farmers_crop_marketplace;

-- 1. FARMER TABLE
CREATE TABLE Farmer (
    FarmerID INT PRIMARY KEY AUTO_INCREMENT,
    FarmerName VARCHAR(100) NOT NULL,
    Phone VARCHAR(15) UNIQUE NOT NULL,
    Location VARCHAR(150)
);

-- 2. BUYER TABLE
CREATE TABLE Buyer (
    BuyerID INT PRIMARY KEY AUTO_INCREMENT,
    BuyerName VARCHAR(100) NOT NULL,
    Phone VARCHAR(15) UNIQUE NOT NULL,
    Address VARCHAR(200)
);

-- 3. CROP TABLE
CREATE TABLE Crop (
    CropID INT PRIMARY KEY AUTO_INCREMENT,
    FarmerID INT NOT NULL,
    CropName VARCHAR(100) NOT NULL,
    QuantityAvailable DECIMAL(10,2) NOT NULL,
    UnitPrice DECIMAL(10,2) NOT NULL,
    HarvestDate DATE,
    Status VARCHAR(30) DEFAULT 'AVAILABLE',

    CONSTRAINT fk_crop_farmer
        FOREIGN KEY (FarmerID)
        REFERENCES Farmer(FarmerID),

    CONSTRAINT chk_crop_quantity
        CHECK (QuantityAvailable >= 0),

    CONSTRAINT chk_crop_price
        CHECK (UnitPrice >= 0)
);

-- 4. ORDERS TABLE
CREATE TABLE Orders (
    OrderID INT PRIMARY KEY AUTO_INCREMENT,
    BuyerID INT NOT NULL,
    CropID INT NOT NULL,
    QuantityOrdered DECIMAL(10,2) NOT NULL,
    OrderDate DATE NOT NULL,
    OrderStatus VARCHAR(30) DEFAULT 'PENDING',

    CONSTRAINT fk_order_buyer
        FOREIGN KEY (BuyerID)
        REFERENCES Buyer(BuyerID),

    CONSTRAINT fk_order_crop
        FOREIGN KEY (CropID)
        REFERENCES Crop(CropID),

    CONSTRAINT chk_order_quantity
        CHECK (QuantityOrdered > 0)
);

-- Insert sample farmers
INSERT INTO Farmer (FarmerName, Phone, Location)
VALUES
('Ravi Kumar', '9876543210', 'Palakkad'),
('Suresh', '9876543211', 'Coimbatore');

-- Insert sample buyers
INSERT INTO Buyer (BuyerName, Phone, Address)
VALUES
('Arun', '9876543212', 'Chennai'),
('Meena', '9876543213', 'Erode');

-- Insert sample crops
INSERT INTO Crop (FarmerID, CropName, QuantityAvailable, UnitPrice, HarvestDate)
VALUES
(1, 'Rice', 500.00, 35.00, '2026-11-20'),
(1, 'Coconut', 200.00, 25.00, '2026-11-25'),
(2, 'Tomato', 150.00, 30.00, '2026-11-28');

-- Insert sample orders
INSERT INTO Orders (BuyerID, CropID, QuantityOrdered, OrderDate)
VALUES
(1, 1, 50.00, '2026-12-01'),
(2, 3, 20.00, '2026-12-02');

-- Display all records
SELECT * FROM Farmer;
SELECT * FROM Buyer;
SELECT * FROM Crop;
SELECT * FROM Orders;

-- Display table relationships through JOIN
SELECT
    o.OrderID,
    b.BuyerName,
    c.CropName,
    f.FarmerName,
    o.QuantityOrdered,
    o.OrderStatus
FROM Orders o
JOIN Buyer b ON o.BuyerID = b.BuyerID
JOIN Crop c ON o.CropID = c.CropID
JOIN Farmer f ON c.FarmerID = f.FarmerID;