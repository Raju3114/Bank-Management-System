package com.bank.dao;

import com.bank.model.Transaction;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Interface defining Data Access Object (DAO) operations for Transaction entities.
 */
public interface TransactionDAO {

    /**
     * Inserts a transaction record in the database.
     * @param transaction the transaction details
     * @return the created transaction with DB generated ID
     */
    Transaction create(Transaction transaction);

    /**
     * Inserts a transaction record using an active transaction connection.
     * @param conn the active SQL Connection
     * @param transaction the transaction details
     * @return the created transaction with DB generated ID
     */
    Transaction create(java.sql.Connection conn, Transaction transaction);


    /**
     * Retrieves all transactions logged in the bank.
     * @return List of Transactions
     */
    List<Transaction> findAll();

    /**
     * Finds all transactions associated with a specific account number.
     * @param accountNumber the 12-digit account number
     * @return List of Transactions for that account
     */
    List<Transaction> findByAccountNumber(String accountNumber);

    /**
     * Finds transactions for a specific account within a date and time range.
     * @param accountNumber the account number
     * @param start the start date time
     * @param end the end date time
     * @return List of Transactions in the date range
     */
    List<Transaction> findByDateRange(String accountNumber, LocalDateTime start, LocalDateTime end);

    /**
     * Finds the latest 10 transactions for a specific account.
     * @param accountNumber the account number
     * @return List of latest 10 Transactions
     */
    List<Transaction> findLatest10(String accountNumber);
}
