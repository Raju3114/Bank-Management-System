-- ============================================================================
-- DATABASE SCHEMA: Bank Management System
-- Purpose: Academic database design in Third Normal Form (3NF)
-- Target DBMS: MySQL
-- ============================================================================

-- Create Database
CREATE DATABASE IF NOT EXISTS bank_db;
USE bank_db;

-- 1. CUSTOMERS TABLE
-- Stores profile information for bank customers.
CREATE TABLE IF NOT EXISTS customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone_number VARCHAR(15) UNIQUE NOT NULL,
    address TEXT,
    date_created TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_customer_email (email),
    INDEX idx_customer_name (full_name)
) ENGINE=InnoDB;

-- 2. ACCOUNTS TABLE
-- Stores account details, linked to customers.
-- Refers to customers(id) with ON DELETE RESTRICT to prevent deleting a customer with active accounts.
CREATE TABLE IF NOT EXISTS accounts (
    account_number VARCHAR(12) PRIMARY KEY,
    customer_id INT NOT NULL,
    account_type VARCHAR(10) NOT NULL, -- 'SAVINGS' or 'CURRENT'
    balance DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE', -- 'ACTIVE' or 'CLOSED'
    CONSTRAINT fk_account_customer FOREIGN KEY (customer_id) 
        REFERENCES customers(id) ON DELETE RESTRICT,
    CONSTRAINT chk_account_type CHECK (account_type IN ('SAVINGS', 'CURRENT')),
    CONSTRAINT chk_account_status CHECK (status IN ('ACTIVE', 'CLOSED'))
) ENGINE=InnoDB;

-- 3. TRANSACTIONS TABLE
-- Stores transaction history.
-- Refers to accounts(account_number) with ON DELETE RESTRICT.
CREATE TABLE IF NOT EXISTS transactions (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(12) NOT NULL,
    transaction_type VARCHAR(15) NOT NULL, -- 'DEPOSIT', 'WITHDRAWAL', 'TRANSFER_OUT', 'TRANSFER_IN'
    amount DECIMAL(15, 2) NOT NULL,
    description VARCHAR(255),
    date_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transaction_account FOREIGN KEY (account_number) 
        REFERENCES accounts(account_number) ON DELETE RESTRICT,
    CONSTRAINT chk_transaction_type CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_OUT', 'TRANSFER_IN')),
    CONSTRAINT chk_transaction_amount CHECK (amount > 0)
) ENGINE=InnoDB;

-- ============================================================================
-- SAMPLE DATA SEEDING
-- Use these statements to populate the database for local testing.
-- ============================================================================

-- Insert sample customers
INSERT INTO customers (full_name, email, phone_number, address) VALUES
('Aarav Sharma', 'aarav.sharma@example.com', '+919876543210', '123, Park Street, Kolkata, West Bengal'),
('Priya Patel', 'priya.patel@example.com', '+919876543211', '45, MG Road, Bengaluru, Karnataka'),
('Rohan Das', 'rohan.das@example.com', '+919876543212', '78, Gachibowli, Hyderabad, Telangana')
ON DUPLICATE KEY UPDATE id=id;

-- Insert sample accounts (Linked to seed customers)
-- Assuming customer IDs are 1, 2, 3
INSERT INTO accounts (account_number, customer_id, account_type, balance) VALUES
('100100000001', 1, 'SAVINGS', 5000.00),
('100200000001', 1, 'CURRENT', 15000.00),
('100100000002', 2, 'SAVINGS', 12000.00),
('100100000003', 3, 'SAVINGS', 300.00) -- near minimum balance
ON DUPLICATE KEY UPDATE account_number=account_number;

-- Insert sample transactions
INSERT INTO transactions (account_number, transaction_type, amount, description) VALUES
('100100000001', 'DEPOSIT', 5000.00, 'Initial deposit'),
('100200000001', 'DEPOSIT', 15000.00, 'Current account initialization'),
('100100000002', 'DEPOSIT', 12000.00, 'Initial deposit'),
('100100000003', 'DEPOSIT', 300.00, 'Initial deposit')
ON DUPLICATE KEY UPDATE transaction_id=transaction_id;
