package com.bank.service;

import com.bank.dao.CustomerDAO;
import com.bank.exception.CustomerNotFoundException;
import com.bank.exception.InvalidAmountException;
import com.bank.model.Customer;
import com.bank.util.ValidationUtil;

import java.util.List;

/**
 * Service class handling business logic for Customers.
 * Integrates input validation and translates DAO operations into student-explainable business rules.
 */
public class CustomerService {

    private final CustomerDAO customerDAO;

    public CustomerService(CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }

    /**
     * Registers a new customer after checking details.
     */
    public Customer registerCustomer(String fullName, String email, String phoneNumber, String address) throws InvalidAmountException {
        if (!ValidationUtil.isValidName(fullName)) {
            throw new IllegalArgumentException("Invalid Name. Names must only contain alphabetic letters and spaces, and be at least 2 characters long.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid Email format.");
        }
        if (!ValidationUtil.isValidPhone(phoneNumber)) {
            throw new IllegalArgumentException("Invalid Phone number. Must be between 10 and 15 digits.");
        }

        Customer customer = new Customer(fullName, email, phoneNumber, address);
        return customerDAO.create(customer);
    }

    /**
     * Updates an existing customer's information.
     */
    public void updateCustomer(int id, String fullName, String email, String phoneNumber, String address) throws CustomerNotFoundException {
        Customer existing = customerDAO.findById(id);
        if (existing == null) {
            throw new CustomerNotFoundException("Customer with ID " + id + " not found.");
        }

        if (!ValidationUtil.isValidName(fullName)) {
            throw new IllegalArgumentException("Invalid Name. Names must only contain alphabetic letters and spaces.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid Email format.");
        }
        if (!ValidationUtil.isValidPhone(phoneNumber)) {
            throw new IllegalArgumentException("Invalid Phone number. Must be between 10 and 15 digits.");
        }

        existing.setFullName(fullName);
        existing.setEmail(email);
        existing.setPhoneNumber(phoneNumber);
        existing.setAddress(address);

        customerDAO.update(existing);
    }

    /**
     * Deletes a customer by ID if they have no active accounts.
     */
    public void deleteCustomer(int id) throws CustomerNotFoundException {
        Customer existing = customerDAO.findById(id);
        if (existing == null) {
            throw new CustomerNotFoundException("Customer with ID " + id + " not found.");
        }
        
        boolean deleted = customerDAO.delete(id);
        if (!deleted) {
            throw new IllegalStateException("Failed to delete customer. Ensure the customer has no active bank accounts first.");
        }
    }

    /**
     * Retrieves details of a specific customer by ID.
     */
    public Customer getCustomerById(int id) throws CustomerNotFoundException {
        Customer customer = customerDAO.findById(id);
        if (customer == null) {
            throw new CustomerNotFoundException("Customer with ID " + id + " not found.");
        }
        return customer;
    }

    /**
     * Searches for customers by their names.
     */
    public List<Customer> searchCustomersByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Search term cannot be empty.");
        }
        return customerDAO.findByName(name.trim());
    }

    /**
     * Lists all customers registered in the system.
     */
    public List<Customer> getAllCustomers() {
        return customerDAO.findAll();
    }
}
