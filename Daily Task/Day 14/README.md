# Day 14 – Streams API

## Objective
Learn and apply Java Streams API, intermediate and terminal operations, and the Collectors API.

## Topics Covered
- Stream creation
- Intermediate operations: `filter()`, `map()`, `flatMap()`, `sorted()`, `distinct()`, `limit()`
- Terminal operations: `reduce()`, `collect()`, `count()`, `anyMatch()`
- Collectors: `groupingBy()`, `partitioningBy()`, `toMap()`, `joining()`, `summarizingDouble()`, `averagingDouble()`, `summingDouble()`
- Lazy evaluation
- Sequential and parallel streams

## Practical Implementation

### 1. Sales Analytics
Implemented `SalesAnalytics.java` using 1,000 sample orders.

Features:
- Revenue grouped by category
- Top 3 customers by revenue
- Orders partitioned by status
- Average basket size
- Distinct, sorted, comma-separated product names
- Revenue summary statistics
- Sequential vs parallel processing comparison

### 2. Marketplace Reports
Implemented `MarketplaceReports.java` using the Day 12 marketplace model.

Reports include:
1. Revenue by order status
2. Orders partitioned by completion status
3. Total revenue
4. Average order value
5. Revenue by buyer
6. Order count by status
7. Order ID-to-total map
8. Joined order IDs
9. Revenue summary statistics
10. Top 3 buyers by revenue

## Testing
- Compiled successfully using `javac`.
- Tested all 10 marketplace report methods.
- Verified the sample total revenue of ₹1,800 and average order value of ₹450.
- Sequential and parallel calculations produced matching results in the sample run.

## Key Learning
Streams allow declarative data processing without explicit external mutation. Collectors simplify grouping, partitioning, aggregation, mapping, and joining.