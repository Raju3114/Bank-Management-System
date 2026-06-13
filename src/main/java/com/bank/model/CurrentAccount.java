package com.bank.model;

import com.bank.exception.InsufficientBalanceException;
import java.time.LocalDateTime;

/**
 * Class representing a Current Account.
 * Demonstrates Inheritance and Polymorphic method overriding.
 * Enforces an overdraft limit rule: the balance can go negative down to -$1,000.
 */
public class CurrentAccount extends Account {

    public static final double OVERDRAFT_LIMIT = 1000.0; // allows balance down to -1000.0

    // Constructors
    public CurrentAccount() {
        super();
    }

    public CurrentAccount(String accountNumber, Integer customerId, double balance) {
        super(accountNumber, customerId, AccountType.CURRENT, balance);
    }

    public CurrentAccount(String accountNumber, Integer customerId, double balance, LocalDateTime createdDate, AccountStatus status) {
        super(accountNumber, customerId, AccountType.CURRENT, balance, createdDate, status);
    }

    /**
     * Overrides and implements the account-specific validation for withdrawals.
     * Checks if the withdrawal exceeds the allowed overdraft limit.
     */
    @Override
    public void validateWithdrawal(double amount) throws InsufficientBalanceException {
        if (getBalance() - amount < -OVERDRAFT_LIMIT) {
            throw new InsufficientBalanceException("Current account overdraft limit is $" + OVERDRAFT_LIMIT 
                    + " (minimum balance allowed: -$" + OVERDRAFT_LIMIT + "). Current balance: $" + getBalance() 
                    + ", attempted withdrawal: $" + amount + " (which would leave $" + (getBalance() - amount) + ").");
        }
    }
}
