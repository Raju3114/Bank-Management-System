package com.bank.dao;

import com.bank.model.Account;
import com.bank.model.AccountStatus;
import java.util.List;

/**
 * Interface defining Data Access Object (DAO) operations for Account entities.
 * Promotes DIP by coding to interfaces.
 */
public interface AccountDAO {
    
    /**
     * Inserts a new account record (Savings or Current) into the database.
     * @param account the account object to save
     * @return the created account object
     */
    Account create(Account account);
    /**
     * Updates only the balance of a specific account in the database.
     * @param accountNumber the account number
     * @param newBalance the new balance amount
     * @return true if successful, false otherwise
     */
    boolean updateBalance(String accountNumber, double newBalance);

    /**
     * Updates only the balance of a specific account using an active transaction connection.
     * @param conn the active SQL Connection
     * @param accountNumber the account number
     * @param newBalance the new balance amount
     * @return true if successful, false otherwise
     */
    boolean updateBalance(java.sql.Connection conn, String accountNumber, double newBalance);

    /**
     * Updates the status (e.g. ACTIVE or CLOSED) of a specific account.
     * Used for soft closing accounts.
     * @param accountNumber the account number
     * @param status the new status
     * @return true if successful, false otherwise
     */
    boolean updateStatus(String accountNumber, AccountStatus status);

    /**
     * Finds an account by its unique 12-digit account number.
     * Automatically returns the correct polymorphic type (SavingsAccount or CurrentAccount).
     * @param accountNumber the account number
     * @return the Account object, or null if not found
     */
    Account findByAccountNumber(String accountNumber);

    /**
     * Finds all accounts owned by a specific customer.
     * @param customerId the customer ID
     * @return List of Accounts owned by the customer
     */
    List<Account> findByCustomerId(int customerId);

    /**
     * Retrieves all account records in the database.
     * @return List of all Accounts
     */
    List<Account> findAll();
}
