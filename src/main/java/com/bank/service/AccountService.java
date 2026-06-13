package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.dao.CustomerDAO;
import com.bank.exception.AccountNotFoundException;
import com.bank.exception.CustomerNotFoundException;
import com.bank.exception.InsufficientBalanceException;
import com.bank.exception.InvalidAmountException;
import com.bank.model.*;
import com.bank.util.AccountNumberGenerator;

import java.util.List;

/**
 * Service class handling business logic for Bank Accounts.
 * Coordinates customer relationships, types checks, and closing procedures.
 */
public class AccountService {

    private final AccountDAO accountDAO;
    private final CustomerDAO customerDAO;

    public AccountService(AccountDAO accountDAO, CustomerDAO customerDAO) {
        this.accountDAO = accountDAO;
        this.customerDAO = customerDAO;
    }

    /**
     * Opens a new Savings Account for a customer.
     */
    public Account openSavingsAccount(int customerId, double initialDeposit) 
            throws CustomerNotFoundException, InvalidAmountException, InsufficientBalanceException {
        
        // 1. Verify Customer Exists
        Customer customer = customerDAO.findById(customerId);
        if (customer == null) {
            throw new CustomerNotFoundException("Cannot open account: Customer with ID " + customerId + " not found.");
        }

        // 2. Validate Opening Deposit
        if (initialDeposit < SavingsAccount.MINIMUM_BALANCE) {
            throw new InsufficientBalanceException("Savings Account opening deposit must be at least $" 
                    + SavingsAccount.MINIMUM_BALANCE + ". Provided: $" + initialDeposit);
        }

        // 3. Generate Unique Account Number (guaranteeing collision check)
        String accountNumber;
        do {
            accountNumber = AccountNumberGenerator.generateSavingsAccountNumber();
        } while (accountDAO.findByAccountNumber(accountNumber) != null);

        // 4. Save Savings Account
        Account account = new SavingsAccount(accountNumber, customerId, initialDeposit);
        return accountDAO.create(account);
    }

    /**
     * Opens a new Current Account for a customer.
     */
    public Account openCurrentAccount(int customerId, double initialDeposit) 
            throws CustomerNotFoundException, InvalidAmountException {
        
        // 1. Verify Customer Exists
        Customer customer = customerDAO.findById(customerId);
        if (customer == null) {
            throw new CustomerNotFoundException("Cannot open account: Customer with ID " + customerId + " not found.");
        }

        // 2. Validate Deposit
        if (initialDeposit < 0) {
            throw new InvalidAmountException("Opening deposit for Current Account cannot be negative. Provided: $" + initialDeposit);
        }

        // 3. Generate Unique Account Number
        String accountNumber;
        do {
            accountNumber = AccountNumberGenerator.generateCurrentAccountNumber();
        } while (accountDAO.findByAccountNumber(accountNumber) != null);

        // 4. Save Current Account
        Account account = new CurrentAccount(accountNumber, customerId, initialDeposit);
        return accountDAO.create(account);
    }

    /**
     * Closes an existing account.
     * Enforces the business rule: An account cannot be closed unless its balance is exactly zero.
     */
    public void closeAccount(String accountNumber) throws AccountNotFoundException, InsufficientBalanceException {
        Account account = accountDAO.findByAccountNumber(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("Account " + accountNumber + " not found.");
        }
        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new IllegalStateException("Account " + accountNumber + " is already closed.");
        }

        // Business rule: balance must be zero
        if (account.getBalance() != 0.0) {
            throw new InsufficientBalanceException("Account " + accountNumber + " cannot be closed because it has a remaining balance of $" 
                    + account.getBalance() + ". Please withdraw or transfer all funds before closing.");
        }

        accountDAO.updateStatus(accountNumber, AccountStatus.CLOSED);
    }

    /**
     * Finds account details by account number.
     */
    public Account getAccountDetails(String accountNumber) throws AccountNotFoundException {
        Account account = accountDAO.findByAccountNumber(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("Account " + accountNumber + " not found.");
        }
        return account;
    }

    /**
     * Lists all accounts owned by a specific customer.
     */
    public List<Account> getAccountsByCustomer(int customerId) throws CustomerNotFoundException {
        if (customerDAO.findById(customerId) == null) {
            throw new CustomerNotFoundException("Customer with ID " + customerId + " not found.");
        }
        return accountDAO.findByCustomerId(customerId);
    }

    /**
     * Lists all accounts in the system.
     */
    public List<Account> getAllAccounts() {
        return accountDAO.findAll();
    }
}
