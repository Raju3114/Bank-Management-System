package com.bank.dao;

import com.bank.exception.DatabaseException;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;
import com.bank.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Concrete JDBC implementation of the TransactionDAO interface.
 * Implements transaction logging, range lookups, and account history searches.
 */
public class TransactionDAOImpl implements TransactionDAO {

    @Override
    public Transaction create(Transaction transaction) {
        // standalone creation: opens connection, delegates execution, closes connection
        try (Connection conn = DatabaseConnection.getConnection()) {
            return create(conn, transaction);
        } catch (SQLException e) {
            throw new DatabaseException("Error acquiring connection for transaction: " + e.getMessage(), e);
        }
    }

    @Override
    public Transaction create(Connection conn, Transaction transaction) {
        String sql = "INSERT INTO transactions (account_number, transaction_type, amount, description, date_time) VALUES (?, ?, ?, ?, ?)";
        
        // Note: Do NOT use try-with-resources on 'conn' as the caller owns the transaction boundary.
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, transaction.getAccountNumber());
            stmt.setString(2, transaction.getTransactionType().name());
            stmt.setDouble(3, transaction.getAmount());
            stmt.setString(4, transaction.getDescription());
            stmt.setTimestamp(5, Timestamp.valueOf(transaction.getDateTime()));
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Creating transaction log failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    transaction.setTransactionId(generatedKeys.getInt(1));
                } else {
                    throw new DatabaseException("Creating transaction log failed, no ID obtained.");
                }
            }
            return transaction;
        } catch (SQLException e) {
            throw new DatabaseException("Error creating transaction in database: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Transaction> findAll() {
        String sql = "SELECT * FROM transactions ORDER BY date_time DESC";
        List<Transaction> transactions = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                transactions.add(mapRowToTransaction(rs));
            }
            return transactions;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving all transactions: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Transaction> findByAccountNumber(String accountNumber) {
        String sql = "SELECT * FROM transactions WHERE account_number = ? ORDER BY date_time DESC";
        List<Transaction> transactions = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, accountNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapRowToTransaction(rs));
                }
            }
            return transactions;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving transactions for account: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Transaction> findByDateRange(String accountNumber, LocalDateTime start, LocalDateTime end) {
        String sql = "SELECT * FROM transactions WHERE account_number = ? AND date_time BETWEEN ? AND ? ORDER BY date_time DESC";
        List<Transaction> transactions = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, accountNumber);
            stmt.setTimestamp(2, Timestamp.valueOf(start));
            stmt.setTimestamp(3, Timestamp.valueOf(end));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapRowToTransaction(rs));
                }
            }
            return transactions;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving transactions in date range: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Transaction> findLatest10(String accountNumber) {
        String sql = "SELECT * FROM transactions WHERE account_number = ? ORDER BY date_time DESC LIMIT 10";
        List<Transaction> transactions = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, accountNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapRowToTransaction(rs));
                }
            }
            return transactions;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving latest 10 transactions: " + e.getMessage(), e);
        }
    }

    private Transaction mapRowToTransaction(ResultSet rs) throws SQLException {
        return new Transaction(
            rs.getInt("transaction_id"),
            rs.getString("account_number"),
            TransactionType.valueOf(rs.getString("transaction_type")),
            rs.getDouble("amount"),
            rs.getString("description"),
            rs.getTimestamp("date_time").toLocalDateTime()
        );
    }
}
