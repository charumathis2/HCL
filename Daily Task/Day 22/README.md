# Day 22 – SQL Transactions

## Topics Covered
- ACID properties
- START TRANSACTION
- COMMIT and ROLLBACK
- SAVEPOINT
- Autocommit
- Concurrent transactions
- Lost update problem
- SELECT ... FOR UPDATE
- Row-level locking

## Bank Transfer Lab
Created a bank account table and demonstrated:
1. Successful balance transfer using COMMIT.
2. Forced rollback to restore the previous balance.
3. SAVEPOINT and ROLLBACK TO SAVEPOINT.

## Concurrency Testing
Used two separate MySQL sessions to demonstrate:
- Lost update problem.
- Concurrent access to the same account.
- Row locking using SELECT ... FOR UPDATE.
- Preventing lost updates by waiting for the first transaction to COMMIT.

## Result
The final account balance correctly reflected both withdrawals after applying row-level locking.

## Files
- transactions.sql
- README.md
- Screenshots/
