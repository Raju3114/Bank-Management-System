package com.bank.dao;

import com.bank.exception.DatabaseException;
import com.bank.model.*;
import com.bank.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Concrete JDBC implementation of the AccountDAO interface.
 * Uses PreparedStatements and translates MySQL account records into 
 * polymorphically correct SavingsAccount or CurrentAccount objects.
 */
public class AccountDAOImpl implements AccountDAO {

    @Override
    public Account create(Account account) {
        String sql = "INSERT INTO accounts (account_number, customer_id, account_type, balance, created_date, status) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, account.getAccountNumber());
            stmt.setInt(2, account.getCustomerId());
            stmt.setString(3, account.getAccountType().name());
            stmt.setDouble(4, account.getBalance());
            stmt.setTimestamp(5, Timestamp.valueOf(account.getCreatedDate()));
            stmt.setString(6, account.getStatus().name());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Creating account failed, no rows affected.");
            }
            return account;
        } catch (SQLException e) {
            throw new DatabaseException("Error creating account in database: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateBalance(String accountNumber, double newBalance) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return updateBalance(conn, accountNumber, newBalance);
        } catch (SQLException e) {
            throw new DatabaseException("Error acquiring connection for balance update: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateBalance(Connection conn, String accountNumber, double newBalance) {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, newBalance);
            stmt.setString(2, accountNumber);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating account balance in database: " + e.getMessage(), e);
        }
    }


    @Override
    public boolean updateStatus(String accountNumber, AccountStatus status) {
        String sql = "UPDATE accounts SET status = ? WHERE account_number = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status.name());
            stmt.setString(2, accountNumber);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating account status: " + e.getMessage(), e);
        }
    }

    @Override
    public Account findByAccountNumber(String accountNumber) {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, accountNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToAccount(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error searching account by account number: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Account> findByCustomerId(int customerId) {
        String sql = "SELECT * FROM accounts WHERE customer_id = ?";
        List<Account> accounts = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    accounts.add(mapRowToAccount(rs));
                }
            }
            return accounts;
        } catch (SQLException e) {
            throw new DatabaseException("Error searching accounts by customer ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Account> findAll() {
        String sql = "SELECT * FROM accounts";
        List<Account> accounts = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                accounts.add(mapRowToAccount(rs));
            }
            return accounts;
        } catch (SQLException e) {
            throw new DatabaseException("Error listing all accounts: " + e.getMessage(), e);
        }
    }

    /**
     * Map ResultSet row to appropriate polymorphically instanced SavingsAccount or CurrentAccount object.
     * Demonstrates Polymorphism and Database-to-Object mapping.
     */
    private Account mapRowToAccount(ResultSet rs) throws SQLException {
        String accountNumber = rs.getString("account_number");
        int customerId = rs.getInt("customer_id");
        String accountTypeStr = rs.getString("account_type");
        double balance = rs.getDouble("balance");
        LocalDateTime createdDate = rs.getTimestamp("created_date").toLocalDateTime();
        String statusStr = rs.getString("status");

        AccountType type = AccountType.valueOf(accountTypeStr);
        AccountStatus status = AccountStatus.valueOf(statusStr);

        if (type == AccountType.SAVINGS) {
            return new SavingsAccount(accountNumber, customerId, balance, createdDate, status);
        } else {
            return new CurrentAccount(accountNumber, customerId, balance, createdDate, status);
        }
    }
}
