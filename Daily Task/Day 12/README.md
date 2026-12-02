# Farmers' Crop Marketplace

## 1. Project Overview

Farmers' Crop Marketplace is a Core Java console-based application that connects farmers and buyers through a simple digital marketplace.

Farmers can register, list their crops, manage crop details, and track orders. Buyers can register, browse available crops, search for products, and place orders.

The application uses in-memory collections to manage data without requiring a database.

## 2. Features

### Farmer Portal
- Register farmers.
- Add new crop listings.
- View all crop listings.
- Update crop quantity and price.
- Remove crop listings.

### Buyer Portal
- Register buyers.
- View available crops.
- Search crops by name or category.
- Place orders for available crops.
- View order history.
- Update order status.

### Order Management
- Generate unique order IDs.
- Calculate total order price.
- Automatically reduce crop stock after successful orders.
- Track order status:
  - PLACED
  - CONFIRMED
  - REJECTED
  - COMPLETED
  - CANCELLED
- Handle insufficient quantity errors.

## 3. Technologies Used

- Java
- Object-Oriented Programming
- Collections Framework (ArrayList, HashMap, HashSet)
- Generics
- Exception Handling
- Custom Exceptions
- Enums
- Java Streams and Lambda Expressions
- LocalDate API

## 4. Project Structure

```text
Day 12/
├── src/
│   └── marketplace/
│       ├── app/
│       │   └── MarketplaceApplication.java
│       ├── exception/
│       │   ├── CropNotFoundException.java
│       │   └── InsufficientQuantityException.java
│       ├── model/
│       │   ├── User.java
│       │   ├── Farmer.java
│       │   ├── Buyer.java
│       │   ├── Crop.java
│       │   ├── Order.java
│       │   └── OrderStatus.java
│       ├── repository/
│       │   ├── FarmerRepository.java
│       │   ├── CropRepository.java
│       │   └── OrderRepository.java
│       └── service/
│           └── MarketplaceService.java
├── out/
├── README.md
└── .gitignore
```

## 5. Compilation and Execution

Open PowerShell in the Day 12 directory.

### Compile

```powershell
$files = Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
New-Item -ItemType Directory -Force out
javac -Xlint:all -d out $files
```

### Run

```powershell
java -cp out marketplace.app.MarketplaceApplication
```

## 6. Sample Test Scenario

1. Register a farmer.
2. Add Brinjal with 55 kg quantity at ₹10 per kg.
3. Register a buyer.
4. View available crops.
5. Place an order for 10 kg of Brinjal.
6. Verify the total amount of ₹100.
7. Verify that the available stock decreases to 45 kg.
8. Update the order status to CONFIRMED.
9. View the buyer's order history.
10. Attempt to order 100 kg and verify that the insufficient quantity exception is handled.

## 7. Expected Output

```text
Crop added successfully.
Order placed successfully.
Total: ₹100.0
Status: PLACED
Available Quantity: 45.0 kg

Order status updated!
Status: CONFIRMED

Error: Only 45.0 kg available
```

## 8. Data Storage

This application uses Java collections for temporary in-memory data storage. Data is reset when the application is restarted.

## 9. Conclusion

The Farmers' Crop Marketplace demonstrates Core Java concepts through a practical console application, implementing farmer registration, crop management, buyer registration, order processing, stock management, and exception handling.