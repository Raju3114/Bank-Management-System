package com.bank.model;

import com.bank.exception.InsufficientBalanceException;
import com.bank.exception.InvalidAmountException;
import java.time.LocalDateTime;

/**
 * Abstract class representing a bank account.
 * Demonstrates Abstraction (abstract class/methods) and the Template Method Design Pattern.
 */
public abstract class Account {
    private String accountNumber;
    private Integer customerId;
    private AccountType accountType;
    private double balance;
    private LocalDateTime createdDate;
    private AccountStatus status;

    // Constructors
    protected Account() {}

    protected Account(String accountNumber, Integer customerId, AccountType accountType, double balance) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.accountType = accountType;
        this.balance = balance;
        this.createdDate = LocalDateTime.now();
        this.status = AccountStatus.ACTIVE;
    }

    protected Account(String accountNumber, Integer customerId, AccountType accountType, double balance, LocalDateTime createdDate, AccountStatus status) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.accountType = accountType;
        this.balance = balance;
        this.createdDate = createdDate;
        this.status = status;
    }

    // Abstract method to validate if a withdrawal can proceed.
    // Savings and Current accounts will override this with their custom business logic (Polymorphism).
    public abstract void validateWithdrawal(double amount) throws InsufficientBalanceException;

    /**
     * Concrete Template Method for withdrawing money.
     * Performs common checks, calls the abstract hook to validate account-specific limits,
     * and performs the actual deduction.
     */
    public void withdraw(double amount) throws InsufficientBalanceException, InvalidAmountException {
        if (this.status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Cannot withdraw from a closed account.");
        }
        if (amount <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be greater than zero.");
        }
        
        // Polymorphic check overridden in subclasses
        validateWithdrawal(amount);
        
        this.balance -= amount;
    }

    /**
     * Concrete method to deposit money.
     */
    public void deposit(double amount) throws InvalidAmountException {
        if (this.status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Cannot deposit into a closed account.");
        }
        if (amount <= 0) {
            throw new InvalidAmountException("Deposit amount must be greater than zero.");
        }
        this.balance += amount;
    }

    // Getters and Setters
    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public void setStatus(AccountStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Account{" +
                "accountNumber='" + accountNumber + '\'' +
                ", customerId=" + customerId +
                ", accountType=" + accountType +
                ", balance=" + balance +
                ", createdDate=" + createdDate +
                ", status=" + status +
                '}';
    }
}
