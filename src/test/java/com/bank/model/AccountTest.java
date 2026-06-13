package com.bank.model;

import com.bank.exception.InsufficientBalanceException;
import com.bank.exception.InvalidAmountException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for Account business logic rules.
 * Verifies key polymorphic differences between Savings and Current accounts.
 */
public class AccountTest {

    @Test
    public void testSavingsAccountMinimumBalanceEnforced() {
        // Create savings account with $150 balance
        SavingsAccount savings = new SavingsAccount("100100000001", 1, 150.0);
        
        // Withdrawing $40 should leave $110, which is above the $100 minimum balance.
        assertDoesNotThrow(() -> savings.withdraw(40.0));
        assertEquals(110.0, savings.getBalance());

        // Attempting to withdraw $20 more would leave $90 (below $100 min balance).
        // This should throw InsufficientBalanceException.
        assertThrows(InsufficientBalanceException.class, () -> savings.withdraw(20.0));
        // Verify balance was NOT modified after failed withdrawal
        assertEquals(110.0, savings.getBalance());
    }

    @Test
    public void testCurrentAccountOverdraftAllowed() {
        // Create current account with $100 balance
        CurrentAccount current = new CurrentAccount("100200000001", 1, 100.0);

        // Withdrawing $500 should leave -$400, which is allowed under the $1000 overdraft limit.
        assertDoesNotThrow(() -> current.withdraw(500.0));
        assertEquals(-400.0, current.getBalance());

        // Attempting to withdraw $800 more would leave -$1200 (violating the $1000 overdraft limit).
        // This should throw InsufficientBalanceException.
        assertThrows(InsufficientBalanceException.class, () -> current.withdraw(800.0));
        assertEquals(-400.0, current.getBalance());
    }

    @Test
    public void testNegativeAmountWithdrawalThrowsInvalidAmountException() {
        SavingsAccount savings = new SavingsAccount("100100000001", 1, 500.0);
        
        // Negative amount should throw InvalidAmountException
        assertThrows(InvalidAmountException.class, () -> savings.withdraw(-50.0));
        // Zero amount should throw InvalidAmountException
        assertThrows(InvalidAmountException.class, () -> savings.withdraw(0.0));
    }

    @Test
    public void testClosedAccountThrowsIllegalStateException() {
        SavingsAccount savings = new SavingsAccount("100100000001", 1, 500.0);
        savings.setStatus(AccountStatus.CLOSED);

        // Withdrawal on closed account should throw IllegalStateException
        assertThrows(IllegalStateException.class, () -> savings.withdraw(50.0));
        // Deposit on closed account should throw IllegalStateException
        assertThrows(IllegalStateException.class, () -> savings.deposit(50.0));
    }
}
