package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.dao.TransactionDAO;
import com.bank.exception.*;
import com.bank.model.*;
import com.bank.util.DatabaseConnection;
import com.bank.util.ValidationUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service class handling deposits, withdrawals, transfers, and bank reports.
 * Emphasizes database transactions (ACID properties) for atomic transfers.
 */
public class TransactionService {

    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;

    public TransactionService(AccountDAO accountDAO, TransactionDAO transactionDAO) {
        this.accountDAO = accountDAO;
        this.transactionDAO = transactionDAO;
    }

    /**
     * Deposits money into an active account.
     */
    public void deposit(String accountNumber, double amount) 
            throws AccountNotFoundException, InvalidAmountException {
        
        ValidationUtil.validatePositiveAmount(amount);

        Account account = accountDAO.findByAccountNumber(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("Account " + accountNumber + " not found.");
        }
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account " + accountNumber + " is closed. Cannot deposit.");
        }

        // Apply deposit rules
        account.deposit(amount);

        // Update in database
        accountDAO.updateBalance(accountNumber, account.getBalance());

        // Log transaction
        Transaction txn = new Transaction(accountNumber, TransactionType.DEPOSIT, amount, "Deposit of $" + amount);
        transactionDAO.create(txn);
    }

    /**
     * Withdraws money from an active account, enforcing polymorphic balance limits.
     */
    public void withdraw(String accountNumber, double amount) 
            throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        
        ValidationUtil.validatePositiveAmount(amount);

        Account account = accountDAO.findByAccountNumber(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("Account " + accountNumber + " not found.");
        }
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account " + accountNumber + " is closed. Cannot withdraw.");
        }

        // Apply withdrawal rules (checks minimum balance/overdraft polymorphically)
        account.withdraw(amount);

        // Update in database
        accountDAO.updateBalance(accountNumber, account.getBalance());

        // Log transaction
        Transaction txn = new Transaction(accountNumber, TransactionType.WITHDRAWAL, amount, "Withdrawal of $" + amount);
        transactionDAO.create(txn);
    }

    /**
     * Transfers money between two accounts atomically.
     * Demonstrates ACID Transactions in JDBC.
     */
    public void transfer(String senderAccountNumber, String receiverAccountNumber, double amount) 
            throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        
        ValidationUtil.validatePositiveAmount(amount);

        if (senderAccountNumber.equals(receiverAccountNumber)) {
            throw new IllegalArgumentException("Sender and receiver accounts must be different.");
        }

        // Get active accounts
        Account sender = accountDAO.findByAccountNumber(senderAccountNumber);
        if (sender == null) {
            throw new AccountNotFoundException("Sender account " + senderAccountNumber + " not found.");
        }
        if (sender.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Sender account " + senderAccountNumber + " is closed.");
        }

        Account receiver = accountDAO.findByAccountNumber(receiverAccountNumber);
        if (receiver == null) {
            throw new AccountNotFoundException("Receiver account " + receiverAccountNumber + " not found.");
        }
        if (receiver.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Receiver account " + receiverAccountNumber + " is closed.");
        }

        // Polymorphically check if sender can withdraw
        sender.validateWithdrawal(amount);

        // Execute as Atomic Database Transaction (ACID)
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start Transaction

            // 1. Perform balance changes in memory
            sender.setBalance(sender.getBalance() - amount);
            receiver.setBalance(receiver.getBalance() + amount);

            // 2. Persist balances using the same connection
            accountDAO.updateBalance(conn, senderAccountNumber, sender.getBalance());
            accountDAO.updateBalance(conn, receiverAccountNumber, receiver.getBalance());

            // 3. Log transactions using the same connection
            Transaction senderTxn = new Transaction(senderAccountNumber, TransactionType.TRANSFER_OUT, amount, "Transfer of $" + amount + " to account " + receiverAccountNumber);
            Transaction receiverTxn = new Transaction(receiverAccountNumber, TransactionType.TRANSFER_IN, amount, "Transfer of $" + amount + " from account " + senderAccountNumber);

            transactionDAO.create(conn, senderTxn);
            transactionDAO.create(conn, receiverTxn);

            conn.commit(); // Commit Transaction (Atomicity, Consistency, Isolation, Durability)
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback if any step fails
                } catch (SQLException ex) {
                    throw new DatabaseException("Failed to rollback transaction: " + ex.getMessage(), ex);
                }
            }
            if (e instanceof DatabaseException) {
                throw (DatabaseException) e;
            }
            throw new DatabaseException("Transaction failed and was rolled back: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // Reset connection state
                    conn.close();
                } catch (SQLException e) {
                    throw new DatabaseException("Failed to close connection: " + e.getMessage(), e);
                }
            }
        }
    }

    /**
     * Balance Inquiry.
     */
    public double checkBalance(String accountNumber) throws AccountNotFoundException {
        Account account = accountDAO.findByAccountNumber(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("Account " + accountNumber + " not found.");
        }
        return account.getBalance();
    }

    /**
     * Lists transaction logs.
     */
    public List<Transaction> getTransactionHistory(String accountNumber) throws AccountNotFoundException {
        if (accountDAO.findByAccountNumber(accountNumber) == null) {
            throw new AccountNotFoundException("Account " + accountNumber + " not found.");
        }
        return transactionDAO.findByAccountNumber(accountNumber);
    }

    /**
     * Lists transaction logs filtered by date range.
     */
    public List<Transaction> getTransactionHistoryByDate(String accountNumber, LocalDateTime start, LocalDateTime end) throws AccountNotFoundException {
        if (accountDAO.findByAccountNumber(accountNumber) == null) {
            throw new AccountNotFoundException("Account " + accountNumber + " not found.");
        }
        return transactionDAO.findByDateRange(accountNumber, start, end);
    }

    /**
     * Lists the latest 10 transactions.
     */
    public List<Transaction> getLatest10Transactions(String accountNumber) throws AccountNotFoundException {
        if (accountDAO.findByAccountNumber(accountNumber) == null) {
            throw new AccountNotFoundException("Account " + accountNumber + " not found.");
        }
        return transactionDAO.findLatest10(accountNumber);
    }

    /**
     * Lists all transactions in the system.
     */
    public List<Transaction> getAllTransactions() {
        return transactionDAO.findAll();
    }

    /**
     * Generates a summary report of database metrics using aggregate SQL functions.
     */
    public Map<String, Object> getSystemReport() {
        Map<String, Object> report = new HashMap<>();
        String customerSql = "SELECT COUNT(*) FROM customers";
        String accountSql = "SELECT COUNT(*) FROM accounts";
        String depositSql = "SELECT SUM(amount) FROM transactions WHERE transaction_type = 'DEPOSIT'";
        String withdrawSql = "SELECT SUM(amount) FROM transactions WHERE transaction_type = 'WITHDRAWAL'";
        String transSql = "SELECT COUNT(*) FROM transactions";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement cStmt = conn.prepareStatement(customerSql);
             PreparedStatement aStmt = conn.prepareStatement(accountSql);
             PreparedStatement dStmt = conn.prepareStatement(depositSql);
             PreparedStatement wStmt = conn.prepareStatement(withdrawSql);
             PreparedStatement tStmt = conn.prepareStatement(transSql)) {

            try (ResultSet rs = cStmt.executeQuery()) {
                report.put("totalCustomers", rs.next() ? rs.getInt(1) : 0);
            }
            try (ResultSet rs = aStmt.executeQuery()) {
                report.put("totalAccounts", rs.next() ? rs.getInt(1) : 0);
            }
            try (ResultSet rs = dStmt.executeQuery()) {
                report.put("totalDepositsAmount", rs.next() ? rs.getDouble(1) : 0.0);
            }
            try (ResultSet rs = wStmt.executeQuery()) {
                report.put("totalWithdrawalsAmount", rs.next() ? rs.getDouble(1) : 0.0);
            }
            try (ResultSet rs = tStmt.executeQuery()) {
                report.put("totalTransactionsCount", rs.next() ? rs.getInt(1) : 0);
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to generate summary report: " + e.getMessage(), e);
        }

        return report;
    }
}
