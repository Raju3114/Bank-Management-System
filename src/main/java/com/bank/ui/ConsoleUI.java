package com.bank.ui;

import com.bank.exception.AccountNotFoundException;
import com.bank.exception.CustomerNotFoundException;
import com.bank.exception.InsufficientBalanceException;
import com.bank.exception.InvalidAmountException;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.model.Transaction;
import com.bank.service.AccountService;
import com.bank.service.CustomerService;
import com.bank.service.TransactionService;
import com.bank.util.MenuUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Interactive Command Line Interface for the Bank Management System.
 * Safe scanner parsers are used to avoid infinite input loops or crashes.
 */
public class ConsoleUI {

    private final CustomerService customerService;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final Scanner scanner;

    public ConsoleUI(CustomerService customerService, AccountService accountService, TransactionService transactionService) {
        this.customerService = customerService;
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Entry loop to run the CLI console menu.
     * Safely terminates when standard input is closed or unavailable (headless deployment)
     * instead of crashing with a {@link java.util.NoSuchElementException}.
     */
    public void start() {
        boolean exit = false;
        while (!exit) {
            try {
                displayMainMenu();
                int choice = readInt("Select an option (1-10): ");
                System.out.println();

                switch (choice) {
                    case 1:
                        handleCreateCustomer();
                        break;
                    case 2:
                        handleOpenAccount();
                        break;
                    case 3:
                        handleDeposit();
                        break;
                    case 4:
                        handleWithdraw();
                        break;
                    case 5:
                        handleTransfer();
                        break;
                    case 6:
                        handleViewAccount();
                        break;
                    case 7:
                        handleViewTransactions();
                        break;
                    case 8:
                        handleSearchCustomer();
                        break;
                    case 9:
                        handleReports();
                        break;
                    case 10:
                        exit = true;
                        MenuUtil.printDivider();
                        System.out.println("   Thank you for banking with us. Goodbye!");
                        MenuUtil.printDivider();
                        break;
                    default:
                        MenuUtil.printWarning("Invalid choice. Please select between 1 and 10.");
                }

                if (!exit) {
                    System.out.println("\nPress Enter to continue...");
                    scanner.nextLine();
                }
            } catch (java.util.NoSuchElementException e) {
                // stdin closed / unavailable (e.g., headless deployment): stop the loop gracefully
                System.out.println();
                System.out.println("Console UI stopped: standard input is not available.");
                exit = true;
            } catch (Exception e) {
                MenuUtil.printError("Unexpected system error occurred: " + e.getMessage());
            }
        }
    }

    private void displayMainMenu() {
        MenuUtil.printHeader("NovaBank BANKING PORTAL");
        MenuUtil.printMenuOption("1", "Create Customer Profile");
        MenuUtil.printMenuOption("2", "Open New Bank Account");
        MenuUtil.printMenuOption("3", "Deposit Funds");
        MenuUtil.printMenuOption("4", "Withdraw Funds");
        MenuUtil.printMenuOption("5", "Transfer Money");
        MenuUtil.printMenuOption("6", "View Account Balance & Details");
        MenuUtil.printMenuOption("7", "View Transaction Statements");
        MenuUtil.printMenuOption("8", "Search & Manage Customers");
        MenuUtil.printMenuOption("9", "System Administrative Reports");
        MenuUtil.printMenuOption("10", "Exit Application");
        MenuUtil.printDivider();
    }

    // 1. Create Customer
    private void handleCreateCustomer() {
        System.out.println("=== CREATE CUSTOMER PROFILE ===");
        String name = readLine("Enter Full Name: ");
        String email = readLine("Enter Email Address: ");
        String phone = readLine("Enter Phone Number: ");
        String address = readLine("Enter Physical Address: ");

        try {
            Customer customer = customerService.registerCustomer(name, email, phone, address);
            MenuUtil.printSuccess("Customer Profile created successfully!");
            System.out.println("Generated Customer ID: " + customer.getId());
            System.out.println("Details: " + customer);
        } catch (IllegalArgumentException | InvalidAmountException e) {
            MenuUtil.printError("Input Validation failed: " + e.getMessage());
        }
    }

    // 2. Open Account
    private void handleOpenAccount() {
        System.out.println("=== OPEN NEW BANK ACCOUNT ===");
        int customerId = readInt("Enter Customer ID: ");
        
        System.out.println("Select Account Type:");
        System.out.println("  1. Savings Account (Minimum opening balance: $100.00)");
        System.out.println("  2. Current Account (Allows overdraft up to -$1000.00)");
        int typeChoice = readInt("Enter choice (1-2): ");
        double initialDeposit = readDouble("Enter Initial Deposit Amount: $");

        try {
            Account account;
            if (typeChoice == 1) {
                account = accountService.openSavingsAccount(customerId, initialDeposit);
            } else if (typeChoice == 2) {
                account = accountService.openCurrentAccount(customerId, initialDeposit);
            } else {
                MenuUtil.printWarning("Invalid Account Type selected. Operation cancelled.");
                return;
            }
            MenuUtil.printSuccess("Account opened successfully!");
            System.out.println("Generated Account Number: " + account.getAccountNumber());
            System.out.println("Account Type: " + account.getAccountType());
            System.out.println("Current Balance: $" + account.getBalance());
        } catch (CustomerNotFoundException e) {
            MenuUtil.printError("Error: " + e.getMessage());
        } catch (InsufficientBalanceException e) {
            MenuUtil.printError("Balance Error: " + e.getMessage());
        } catch (InvalidAmountException e) {
            MenuUtil.printError("Invalid Amount: " + e.getMessage());
        }
    }

    // 3. Deposit Money
    private void handleDeposit() {
        System.out.println("=== DEPOSIT MONEY ===");
        String accountNumber = readLine("Enter 12-digit Account Number: ");
        double amount = readDouble("Enter Amount to Deposit: $");

        try {
            transactionService.deposit(accountNumber, amount);
            MenuUtil.printSuccess("Deposited $" + amount + " successfully.");
            double newBalance = transactionService.checkBalance(accountNumber);
            System.out.println("Updated Balance: $" + newBalance);
        } catch (AccountNotFoundException | InvalidAmountException | IllegalStateException e) {
            MenuUtil.printError("Transaction failed: " + e.getMessage());
        }
    }

    // 4. Withdraw Money
    private void handleWithdraw() {
        System.out.println("=== WITHDRAW MONEY ===");
        String accountNumber = readLine("Enter 12-digit Account Number: ");
        double amount = readDouble("Enter Amount to Withdraw: $");

        try {
            transactionService.withdraw(accountNumber, amount);
            MenuUtil.printSuccess("Withdrew $" + amount + " successfully.");
            double newBalance = transactionService.checkBalance(accountNumber);
            System.out.println("Updated Balance: $" + newBalance);
        } catch (AccountNotFoundException | InvalidAmountException | InsufficientBalanceException | IllegalStateException e) {
            MenuUtil.printError("Transaction failed: " + e.getMessage());
        }
    }

    // 5. Transfer Money
    private void handleTransfer() {
        System.out.println("=== TRANSFER FUNDS ===");
        String senderNum = readLine("Enter Source Account Number (Sender): ");
        String receiverNum = readLine("Enter Destination Account Number (Receiver): ");
        double amount = readDouble("Enter Transfer Amount: $");

        try {
            transactionService.transfer(senderNum, receiverNum, amount);
            MenuUtil.printSuccess("Transferred $" + amount + " from " + senderNum + " to " + receiverNum + " successfully.");
            System.out.println("Sender's New Balance: $" + transactionService.checkBalance(senderNum));
        } catch (AccountNotFoundException | InvalidAmountException | InsufficientBalanceException | IllegalArgumentException | IllegalStateException e) {
            MenuUtil.printError("Transfer failed: " + e.getMessage());
        }
    }

    // 6. View Account Details & Balance
    private void handleViewAccount() {
        System.out.println("=== VIEW ACCOUNT DETAILS ===");
        String accountNumber = readLine("Enter 12-digit Account Number: ");

        try {
            Account account = accountService.getAccountDetails(accountNumber);
            Customer customer = customerService.getCustomerById(account.getCustomerId());

            MenuUtil.printDivider();
            System.out.println("  Account Holder : " + customer.getFullName());
            System.out.println("  Customer ID    : " + account.getCustomerId());
            System.out.println("  Account Number : " + account.getAccountNumber());
            System.out.println("  Account Type   : " + account.getAccountType());
            System.out.println("  Status         : " + account.getStatus());
            System.out.println("  Current Balance: $" + account.getBalance());
            if (account.getAccountType() == com.bank.model.AccountType.SAVINGS) {
                System.out.println("  Requirement    : Minimum Balance is $100.00");
            } else {
                System.out.println("  Requirement    : Overdraft Limit is up to -$1,000.00");
            }
            MenuUtil.printDivider();
        } catch (AccountNotFoundException | CustomerNotFoundException e) {
            MenuUtil.printError("Query failed: " + e.getMessage());
        }
    }

    // 7. Transaction Statements
    private void handleViewTransactions() {
        System.out.println("=== TRANSACTION HISTORIES ===");
        String accountNumber = readLine("Enter Account Number: ");

        try {
            // Check account first
            accountService.getAccountDetails(accountNumber);

            System.out.println("Filter Options:");
            System.out.println("  1. View Latest 10 Transactions");
            System.out.println("  2. View Full Statements (All)");
            System.out.println("  3. View Transactions by Date Range");
            int stmtChoice = readInt("Enter choice (1-3): ");

            List<Transaction> transactions;
            if (stmtChoice == 1) {
                transactions = transactionService.getLatest10Transactions(accountNumber);
            } else if (stmtChoice == 2) {
                transactions = transactionService.getTransactionHistory(accountNumber);
            } else if (stmtChoice == 3) {
                String startStr = readLine("Enter Start Date (yyyy-MM-dd HH:mm): ");
                String endStr = readLine("Enter End Date (yyyy-MM-dd HH:mm): ");
                
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                try {
                    LocalDateTime start = LocalDateTime.parse(startStr, formatter);
                    LocalDateTime end = LocalDateTime.parse(endStr, formatter);
                    transactions = transactionService.getTransactionHistoryByDate(accountNumber, start, end);
                } catch (DateTimeParseException e) {
                    MenuUtil.printError("Invalid Date Format. Please use 'yyyy-MM-dd HH:mm' (e.g. 2026-06-12 10:00).");
                    return;
                }
            } else {
                MenuUtil.printWarning("Invalid statement filter. Returning to main menu.");
                return;
            }

            if (transactions.isEmpty()) {
                System.out.println("No transactions found for account " + accountNumber);
                return;
            }

            System.out.println("\n--------------------------------------------------------------------------------------");
            System.out.printf("%-10s | %-12s | %-15s | %-10s | %-35s\n", "TXN ID", "DATE TIME", "TYPE", "AMOUNT", "DESCRIPTION");
            System.out.println("--------------------------------------------------------------------------------------");
            DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            for (Transaction txn : transactions) {
                System.out.printf("%-10d | %-12s | %-15s | $%-9.2f | %-35s\n",
                        txn.getTransactionId(),
                        txn.getDateTime().format(displayFormatter),
                        txn.getTransactionType(),
                        txn.getAmount(),
                        txn.getDescription());
            }
            System.out.println("--------------------------------------------------------------------------------------");

        } catch (AccountNotFoundException e) {
            MenuUtil.printError("Error: " + e.getMessage());
        }
    }

    // 8. Search Customer (Management Submenu)
    private void handleSearchCustomer() {
        System.out.println("=== MANAGE & SEARCH CUSTOMERS ===");
        System.out.println("  1. Search Customer by ID");
        System.out.println("  2. Search Customer by Name");
        System.out.println("  3. List All Customers");
        System.out.println("  4. Update Customer Profile");
        System.out.println("  5. Delete Customer Profile");
        int subChoice = readInt("Enter sub-choice (1-5): ");

        switch (subChoice) {
            case 1:
                int id = readInt("Enter Customer ID: ");
                try {
                    Customer customer = customerService.getCustomerById(id);
                    System.out.println("\nFound Customer Profile:");
                    System.out.println(customer);
                } catch (CustomerNotFoundException e) {
                    MenuUtil.printError("Customer Not Found: " + e.getMessage());
                }
                break;
            case 2:
                String queryName = readLine("Enter part of Name: ");
                List<Customer> list = customerService.searchCustomersByName(queryName);
                if (list.isEmpty()) {
                    System.out.println("No matching customer found.");
                } else {
                    System.out.println("\nMatching Customer Profiles:");
                    for (Customer c : list) {
                        System.out.println(c);
                    }
                }
                break;
            case 3:
                List<Customer> all = customerService.getAllCustomers();
                if (all.isEmpty()) {
                    System.out.println("No customer profiles exist.");
                } else {
                    System.out.println("\nRegistered Customer Profiles:");
                    for (Customer c : all) {
                        System.out.println(c);
                    }
                }
                break;
            case 4:
                int updateId = readInt("Enter ID of customer to update: ");
                try {
                    Customer existing = customerService.getCustomerById(updateId);
                    System.out.println("Current details: " + existing);
                    String name = readLine("Enter New Full Name (Press Enter to keep current): ");
                    if (name.trim().isEmpty()) name = existing.getFullName();
                    
                    String email = readLine("Enter New Email Address (Press Enter to keep current): ");
                    if (email.trim().isEmpty()) email = existing.getEmail();

                    String phone = readLine("Enter New Phone Number (Press Enter to keep current): ");
                    if (phone.trim().isEmpty()) phone = existing.getPhoneNumber();

                    String address = readLine("Enter New Address (Press Enter to keep current): ");
                    if (address.trim().isEmpty()) address = existing.getAddress();

                    customerService.updateCustomer(updateId, name, email, phone, address);
                    MenuUtil.printSuccess("Customer Profile updated successfully.");
                } catch (CustomerNotFoundException | IllegalArgumentException e) {
                    MenuUtil.printError("Update failed: " + e.getMessage());
                }
                break;
            case 5:
                int deleteId = readInt("Enter ID of customer to delete: ");
                try {
                    customerService.deleteCustomer(deleteId);
                    MenuUtil.printSuccess("Customer profile with ID " + deleteId + " has been deleted.");
                } catch (CustomerNotFoundException | IllegalStateException e) {
                    MenuUtil.printError("Deletion failed: " + e.getMessage());
                }
                break;
            default:
                MenuUtil.printWarning("Invalid choice.");
        }
    }

    // 9. Reports
    private void handleReports() {
        System.out.println("=== SYSTEM ADMINISTRATIVE SUMMARY REPORT ===");
        try {
            Map<String, Object> summary = transactionService.getSystemReport();

            MenuUtil.printDivider();
            System.out.println("  Metric                                     | Value");
            MenuUtil.printDivider();
            System.out.printf("  Total Registered Customers                 | %d\n", (Integer) summary.get("totalCustomers"));
            System.out.printf("  Total Opened Accounts                      | %d\n", (Integer) summary.get("totalAccounts"));
            System.out.printf("  Total Bank Deposits Volume                 | $%,.2f\n", (Double) summary.get("totalDepositsAmount"));
            System.out.printf("  Total Bank Withdrawals Volume              | $%,.2f\n", (Double) summary.get("totalWithdrawalsAmount"));
            System.out.printf("  Total Processed Ledger Transactions       | %d\n", (Integer) summary.get("totalTransactionsCount"));
            MenuUtil.printDivider();
        } catch (Exception e) {
            MenuUtil.printError("Failed to fetch statistics: " + e.getMessage());
        }
    }

    // Helper reader methods
    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                MenuUtil.printWarning("Invalid input. Please enter a valid number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                MenuUtil.printWarning("Invalid input. Please enter a valid currency decimal.");
            }
        }
    }
}
