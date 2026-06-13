package com.bank.model;

import com.bank.exception.InsufficientBalanceException;
import java.time.LocalDateTime;

/**
 * Class representing a Savings Account.
 * Demonstrates Inheritance and Polymorphic method overriding.
 * Enforces a minimum balance rule: a withdrawal cannot push the balance below $100.
 */
public class SavingsAccount extends Account {

    public static final double MINIMUM_BALANCE = 100.0;

    // Constructors
    public SavingsAccount() {
        super();
    }

    public SavingsAccount(String accountNumber, Integer customerId, double balance) {
        super(accountNumber, customerId, AccountType.SAVINGS, balance);
    }

    public SavingsAccount(String accountNumber, Integer customerId, double balance, LocalDateTime createdDate, AccountStatus status) {
        super(accountNumber, customerId, AccountType.SAVINGS, balance, createdDate, status);
    }

    /**
     * Overrides and implements the account-specific validation for withdrawals.
     * Checks if the transaction will violate the minimum balance constraint.
     */
    @Override
    public void validateWithdrawal(double amount) throws InsufficientBalanceException {
        if (getBalance() - amount < MINIMUM_BALANCE) {
            throw new InsufficientBalanceException("Savings account requires a minimum balance of $" + MINIMUM_BALANCE 
                    + ". Current balance: $" + getBalance() + ", attempted withdrawal: $" + amount 
                    + " (which would leave $" + (getBalance() - amount) + ").");
        }
    }
}
