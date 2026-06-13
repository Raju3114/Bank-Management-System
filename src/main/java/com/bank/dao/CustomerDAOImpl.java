package com.bank.dao;

import com.bank.exception.DatabaseException;
import com.bank.model.Customer;
import com.bank.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Concrete JDBC implementation of the CustomerDAO interface.
 * Implements CRUD operations using PreparedStatements and try-with-resources.
 */
public class CustomerDAOImpl implements CustomerDAO {

    @Override
    public Customer create(Customer customer) {
        String sql = "INSERT INTO customers (full_name, email, phone_number, address, date_created) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, customer.getFullName());
            stmt.setString(2, customer.getEmail());
            stmt.setString(3, customer.getPhoneNumber());
            stmt.setString(4, customer.getAddress());
            stmt.setTimestamp(5, Timestamp.valueOf(customer.getDateCreated()));
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Creating customer failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    customer.setId(generatedKeys.getInt(1));
                } else {
                    throw new DatabaseException("Creating customer failed, no ID obtained.");
                }
            }
            return customer;
        } catch (SQLException e) {
            throw new DatabaseException("Error creating customer in database: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Customer customer) {
        String sql = "UPDATE customers SET full_name = ?, email = ?, phone_number = ?, address = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, customer.getFullName());
            stmt.setString(2, customer.getEmail());
            stmt.setString(3, customer.getPhoneNumber());
            stmt.setString(4, customer.getAddress());
            stmt.setInt(5, customer.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating customer: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM customers WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting customer. Please verify if the customer has any linked active accounts: " + e.getMessage(), e);
        }
    }

    @Override
    public Customer findById(int id) {
        String sql = "SELECT * FROM customers WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToCustomer(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error searching customer by ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Customer> findByName(String name) {
        String sql = "SELECT * FROM customers WHERE LOWER(full_name) LIKE LOWER(?)";
        List<Customer> customers = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + name + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    customers.add(mapRowToCustomer(rs));
                }
            }
            return customers;
        } catch (SQLException e) {
            throw new DatabaseException("Error searching customers by name: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Customer> findAll() {
        String sql = "SELECT * FROM customers";
        List<Customer> customers = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                customers.add(mapRowToCustomer(rs));
            }
            return customers;
        } catch (SQLException e) {
            throw new DatabaseException("Error listing all customers: " + e.getMessage(), e);
        }
    }

    private Customer mapRowToCustomer(ResultSet rs) throws SQLException {
        return new Customer(
            rs.getInt("id"),
            rs.getString("full_name"),
            rs.getString("email"),
            rs.getString("phone_number"),
            rs.getString("address"),
            rs.getTimestamp("date_created").toLocalDateTime()
        );
    }
}
