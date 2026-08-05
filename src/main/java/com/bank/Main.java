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
 * Entry point for the Bank Management System application.
 * Demonstrates bootstrapping, dependency injection, and clean layer initialization.
 *
 * <p>Run modes:
 * <ul>
 *   <li>Default — starts the REST API plus the interactive Console CLI.</li>
 *   <li>Server-only — starts only the REST API. Enabled with the {@code APP_MODE=server}
 *       environment variable or the {@code --server-only} command-line argument. This is
 *       the recommended mode for production/headless deployment.</li>
 * </ul>
 */
public class Main {

    public static void main(String[] args) {
        boolean serverOnly = isServerOnly(args);
        System.out.println(MenuUtil.BOLD + MenuUtil.GREEN + "Starting NovaBank Banking Portal..." + MenuUtil.RESET);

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

            if (serverOnly) {
                System.out.println(MenuUtil.BOLD + "[APP MODE] Server-only mode. REST API + frontend are running. Press Ctrl+C to stop." + MenuUtil.RESET);
                // Keep the JVM alive; the HTTP server runs on non-daemon executor threads.
                Thread.currentThread().join();
            } else {
                // 3. Initialize User Interface (UI Layer)
                ConsoleUI ui = new ConsoleUI(customerService, accountService, transactionService);

                // 4. Start the interactive console application
                ui.start();
            }

        } catch (Exception e) {
            MenuUtil.printError("Fatal error during application startup: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Determines whether to start in server-only mode via the APP_MODE environment
     * variable or a command-line flag such as {@code --server-only}.
     */
    private static boolean isServerOnly(String[] args) {
        String mode = System.getenv("APP_MODE");
        if (mode != null && mode.trim().equalsIgnoreCase("server")) {
            return true;
        }
        for (String arg : args) {
            if ("--server-only".equalsIgnoreCase(arg) || "--server".equalsIgnoreCase(arg)) {
                return true;
            }
        }
        return false;
    }
}
