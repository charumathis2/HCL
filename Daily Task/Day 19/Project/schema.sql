-- DAY 19: CRUD OPERATIONS
-- Project: Farmers' Crop Marketplace
-- Database Schema

CREATE DATABASE IF NOT EXISTS farmers_crop_marketplace;

USE farmers_crop_marketplace;

-- Drop existing tables in dependency order
DROP TABLE IF EXISTS Orders;
DROP TABLE IF EXISTS Crop;
DROP TABLE IF EXISTS Buyer;
DROP TABLE IF EXISTS Farmer;

-- 1. FARMER TABLE
CREATE TABLE Farmer (
    FarmerID INT PRIMARY KEY AUTO_INCREMENT,
    FarmerName VARCHAR(100) NOT NULL,
    Phone VARCHAR(15) UNIQUE NOT NULL,
    Location VARCHAR(150) NOT NULL,
    Email VARCHAR(100),
    CreatedAt DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 2. BUYER TABLE
CREATE TABLE Buyer (
    BuyerID INT PRIMARY KEY AUTO_INCREMENT,
    BuyerName VARCHAR(100) NOT NULL,
    Phone VARCHAR(15) UNIQUE NOT NULL,
    Address VARCHAR(200),
    Email VARCHAR(100),
    CreatedAt DATETIME DEFAULT CURRENT_TIMESTAMP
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

    FOREIGN KEY (FarmerID)
        REFERENCES Farmer(FarmerID),

    CHECK (QuantityAvailable >= 0),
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

    FOREIGN KEY (BuyerID)
        REFERENCES Buyer(BuyerID),

    FOREIGN KEY (CropID)
        REFERENCES Crop(CropID),

    CHECK (QuantityOrdered > 0)
);

-- Verify table creation
SHOW TABLES;
DESCRIBE Farmer;
DESCRIBE Buyer;
DESCRIBE Crop;
DESCRIBE Orders;