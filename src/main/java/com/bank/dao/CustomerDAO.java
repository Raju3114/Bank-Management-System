package com.bank.dao;

import com.bank.model.Customer;
import java.util.List;

/**
 * Interface defining Data Access Object (DAO) operations for Customer entities.
 * Promotes Dependency Inversion Principle (DIP) by coding to interfaces.
 */
public interface CustomerDAO {
    
    /**
     * Inserts a new customer record into the database.
     * @param customer the customer object containing details to insert
     * @return the customer object containing the database-generated ID
     */
    Customer create(Customer customer);

    /**
     * Updates an existing customer's details in the database.
     * @param customer the customer object with updated details
     * @return true if update was successful, false otherwise
     */
    boolean update(Customer customer);

    /**
     * Deletes a customer record by their ID.
     * @param id the ID of the customer to delete
     * @return true if deletion was successful, false otherwise
     */
    boolean delete(int id);

    /**
     * Finds a customer by their unique ID.
     * @param id the ID of the customer
     * @return Customer object, or null if not found
     */
    Customer findById(int id);

    /**
     * Finds customers whose names contain the query string (case-insensitive).
     * @param name the search query string
     * @return List of matching Customers
     */
    List<Customer> findByName(String name);

    /**
     * Retrieves all customer records in the database.
     * @return List of all Customers
     */
    List<Customer> findAll();
}
