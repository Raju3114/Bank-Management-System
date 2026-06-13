package com.bank;

import com.bank.dao.AccountDAO;
import com.bank.dao.AccountDAOImpl;
import com.bank.dao.CustomerDAO;
import com.bank.dao.CustomerDAOImpl;
import com.bank.dao.TransactionDAO;
import com.bank.dao.TransactionDAOImpl;
import com.bank.service.AccountService;
import com.bank.service.CustomerService;
import com.bank.service.TransactionService;
import com.bank.ui.ConsoleUI;
import com.bank.util.MenuUtil;

/**
 * Entry point for the Bank Management System console application.
 * Demonstrates bootstrapping, dependency injection, and clean layer initialization.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println(MenuUtil.BOLD + MenuUtil.GREEN + "Starting FinCore Banking Portal..." + MenuUtil.RESET);
        
        try {
            // 0. Auto-initialize Database and Schema if missing
            com.bank.util.DatabaseInitializer.initializeDatabase();

            // 1. Initialize Data Access Objects (DAO Layer)
            CustomerDAO customerDAO = new CustomerDAOImpl();
            AccountDAO accountDAO = new AccountDAOImpl();
            TransactionDAO transactionDAO = new TransactionDAOImpl();

            // 2. Inject DAOs into Services (Service Layer / Dependency Injection)
            CustomerService customerService = new CustomerService(customerDAO);
            AccountService accountService = new AccountService(accountDAO, customerDAO);
            TransactionService transactionService = new TransactionService(accountDAO, transactionDAO);

            // 2.5 Start Java built-in HTTP server for the web frontend
            com.bank.http.BankHttpServer.startServer(customerService, accountService, transactionService);

            // 3. Initialize User Interface (UI Layer)
            ConsoleUI ui = new ConsoleUI(customerService, accountService, transactionService);

            // 4. Start the interactive console application
            ui.start();

        } catch (Exception e) {
            MenuUtil.printError("Fatal error during application startup: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
