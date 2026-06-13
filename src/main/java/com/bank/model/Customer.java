package com.bank.model;

import java.time.LocalDateTime;

/**
 * Model class representing a bank Customer.
 * Demonstrates proper encapsulation: private fields with public getters/setters.
 */
public class Customer {
    private Integer id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String address;
    private LocalDateTime dateCreated;

    // Default constructor
    public Customer() {}

    // Constructor without ID (useful for creating new customers before database insertion)
    public Customer(String fullName, String email, String phoneNumber, String address) {
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.dateCreated = LocalDateTime.now();
    }

    // Full constructor
    public Customer(Integer id, String fullName, String email, String phoneNumber, String address, LocalDateTime dateCreated) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.dateCreated = dateCreated;
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public LocalDateTime getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(LocalDateTime dateCreated) {
        this.dateCreated = dateCreated;
    }

    @Override
    public String toString() {
        return "Customer{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", address='" + address + '\'' +
                ", dateCreated=" + dateCreated +
                '}';
    }
}
