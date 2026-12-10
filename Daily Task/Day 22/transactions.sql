-- ==========================================
-- DAY 22: SQL TRANSACTIONS
-- BANK TRANSFER LAB
-- ==========================================

CREATE DATABASE IF NOT EXISTS day22_transactions;
USE day22_transactions;

DROP TABLE IF EXISTS bank_accounts;

CREATE TABLE bank_accounts (
    account_id INT PRIMARY KEY,
    account_holder VARCHAR(100) NOT NULL,
    balance DECIMAL(12,2) NOT NULL CHECK (balance >= 0)
) ENGINE = InnoDB;

INSERT INTO bank_accounts VALUES
(101, 'Arun', 10000.00),
(102, 'Priya', 5000.00),
(103, 'Kumar', 8000.00);

-- Check initial balances
SELECT * FROM bank_accounts;

-- ==========================================
-- TEST 1: SUCCESSFUL BANK TRANSFER
-- Transfer 2000 from Arun to Priya
-- ==========================================

START TRANSACTION;

UPDATE bank_accounts
SET balance = balance - 2000
WHERE account_id = 101;

UPDATE bank_accounts
SET balance = balance + 2000
WHERE account_id = 102;

COMMIT;

SELECT * FROM bank_accounts;

-- ==========================================
-- TEST 2: FORCED FAILURE AND ROLLBACK
-- ==========================================

START TRANSACTION;

UPDATE bank_accounts
SET balance = balance - 1000
WHERE account_id = 101;

-- Check balance before rollback
SELECT * FROM bank_accounts;

ROLLBACK;

-- Balance should return to its previous value
SELECT * FROM bank_accounts;

-- ==========================================
-- TEST 3: SAVEPOINT
-- ==========================================

START TRANSACTION;

UPDATE bank_accounts
SET balance = balance - 500
WHERE account_id = 101;

SAVEPOINT transfer_checkpoint;

UPDATE bank_accounts
SET balance = balance + 500
WHERE account_id = 102;

ROLLBACK TO SAVEPOINT transfer_checkpoint;

COMMIT;

SELECT * FROM bank_accounts;

-- ==========================================
-- TEST 4: AUTOCOMMIT STATUS
-- ==========================================

SELECT @@autocommit;
