# Day 18 – Project ER Diagram
## Farmers' Crop Marketplace

### 1. Project Description
The Farmers' Crop Marketplace connects farmers who list crops with buyers who search for and order available crops.

### 2. Core Database Entities

**FARMER**
- FarmerID – Primary Key
- FarmerName
- Phone
- Location

**CROP**
- CropID – Primary Key
- FarmerID – Foreign Key
- CropName
- QuantityAvailable
- UnitPrice
- HarvestDate
- Status

**BUYER**
- BuyerID – Primary Key
- BuyerName
- Phone
- Address

**ORDERS**
- OrderID – Primary Key
- BuyerID – Foreign Key
- CropID – Foreign Key
- QuantityOrdered
- OrderDate
- OrderStatus

### 3. Relationships and Cardinalities
- FARMER to CROP: 1:N
- BUYER to ORDERS: 1:N
- CROP to ORDERS: 1:N

### 4. ER Diagram

```mermaid
erDiagram
    FARMER ||--o{ CROP : lists
    BUYER ||--o{ ORDERS : places
    CROP ||--o{ ORDERS : included_in

    FARMER {
        int FarmerID PK
        string FarmerName
        string Phone
        string Location
    }

    CROP {
        int CropID PK
        int FarmerID FK
        string CropName
        decimal QuantityAvailable
        decimal UnitPrice
        date HarvestDate
        string Status
    }

    BUYER {
        int BuyerID PK
        string BuyerName
        string Phone
        string Address
    }

    ORDERS {
        int OrderID PK
        int BuyerID FK
        int CropID FK
        decimal QuantityOrdered
        date OrderDate
        string OrderStatus
    }
```

### 5. Key Justification
- FarmerID uniquely identifies each farmer.
- CropID uniquely identifies each crop listing.
- BuyerID uniquely identifies each buyer.
- OrderID uniquely identifies each order.
- Foreign keys maintain referential integrity.

### 6. Conclusion
The database uses primary keys and foreign keys to establish relationships between entities. The one-to-many relationships support crop listings and buyer orders while maintaining data consistency.