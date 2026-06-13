# Bank Management System

A production-style, clean, layered console banking application written in **Java 17**, using **JDBC** and **MySQL** database storage, built using **Maven**. This project is specifically designed to help Software Engineering, Java, and Graduate Trainee candidates demonstrate robust OOP, clean architecture, SOLID principles, database normalization, and transactional integrity during technical interviews.

---

## 1. Project Overview

The **Bank Management System** simulates the core administrative and transactional operations of a retail bank. It provides an interactive command-line interface (CLI) for bank clerks to manage customer profiles, open and close savings/current accounts, execute deposits and withdrawals, perform atomic transfers between accounts, view transaction histories, and view system aggregate financial reports.

---

## 2. Features

*   **Customer Management**: Create, view, update, and delete customer profiles. Query profiles by ID or Name.
*   **Account Management**: Open new Savings or Current accounts with auto-generated unique 12-digit account numbers. Soft-close accounts (only allowed if the balance is exactly zero).
*   **Polymorphic Balance Rules**:
    *   *Savings Account*: Requires maintaining a minimum balance of `$100.00`.
    *   *Current Account*: Allows overdrafts down to a limit of `-$1,000.00`.
*   **Ledger Transactions**:
    *   *Deposit*: Validates positive inputs and adds funds.
    *   *Withdrawal*: Validates bounds and checks account-type balance constraints before debiting.
    *   *Atomic Transfer*: Moves funds from a source account to a destination account atomically using database-level transaction boundaries (`Connection.setAutoCommit(false)`). Rollbacks are executed in case of any midway failure.
*   **Transaction Statements**: View statement logs, filter statements by account, by date range, or fetch the latest 10 transactions.
*   **Administrative Reports**: Generate high-level summary reports (total customers, total accounts, deposit and withdrawal volume, and ledger log count) using SQL aggregate functions.
*   **Robust CLI Experience**: Rich ASCII menus, boxed headers, and ANSI-colored system feedbacks with safe input parsers that prevent infinite loop terminal crashes on invalid inputs.

---

## 3. Technology Stack

*   **Language**: Java 17
*   **Database Interface**: JDBC (Java Database Connectivity)
*   **Database**: MySQL Server
*   **Dependency Management**: Maven 3.x
*   **Unit Testing**: JUnit 5

---

## 4. Software Architecture

The project implements a clean **Layered Architecture (Separation of Concerns)** to decouple user interface actions, business logic, data access queries, and database entities.

```
src/main/java/com/bank/
│
├── Main.java               # Application Bootstrap and Dependency Injection
│
├── model/                  # Data Transfer Objects & Domain Models (OOP Core)
│   ├── Customer.java
│   ├── Account.java        # Abstract Base Account
│   ├── SavingsAccount.java
│   ├── CurrentAccount.java
│   ├── Transaction.java
│   ├── AccountType.java    # Enum
│   ├── AccountStatus.java  # Enum
│   └── TransactionType.java# Enum
│
├── dao/                    # Data Access Objects (JDBC Database queries)
│   ├── CustomerDAO.java & CustomerDAOImpl.java
│   ├── AccountDAO.java & AccountDAOImpl.java
│   └── TransactionDAO.java & TransactionDAOImpl.java
│
├── service/                # Business Logic layer (Validations, Transactions)
│   ├── CustomerService.java
│   ├── AccountService.java
│   └── TransactionService.java
│
├── util/                   # Common Utilities
│   ├── DatabaseConnection.java     # JDBC Connection Manager
│   ├── ValidationUtil.java         # Name, Email, Phone validation Regex
│   ├── AccountNumberGenerator.java # Unique account number generator
│   └── MenuUtil.java               # ASCII UI decorations and ANSI Colors
│
└── exception/              # Custom Checked & Unchecked Exceptions
    ├── CustomerNotFoundException.java
    ├── AccountNotFoundException.java
    ├── InsufficientBalanceException.java
    ├── InvalidAmountException.java
    └── DatabaseException.java
```

---

## 5. Database Schema & Normalization

The system is designed in **3NF (Third Normal Form)** to eliminate data redundancy and preserve relational integrity.

### SQL Tables DDL

```sql
CREATE DATABASE bank_db;
USE bank_db;

CREATE TABLE customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone_number VARCHAR(15) UNIQUE NOT NULL,
    address TEXT,
    date_created TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_customer_email (email),
    INDEX idx_customer_name (full_name)
);

CREATE TABLE accounts (
    account_number VARCHAR(12) PRIMARY KEY,
    customer_id INT NOT NULL,
    account_type VARCHAR(10) NOT NULL,
    balance DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT fk_account_customer FOREIGN KEY (customer_id) 
        REFERENCES customers(id) ON DELETE RESTRICT,
    CONSTRAINT chk_account_type CHECK (account_type IN ('SAVINGS', 'CURRENT')),
    CONSTRAINT chk_account_status CHECK (status IN ('ACTIVE', 'CLOSED'))
);

CREATE TABLE transactions (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(12) NOT NULL,
    transaction_type VARCHAR(15) NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    description VARCHAR(255),
    date_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transaction_account FOREIGN KEY (account_number) 
        REFERENCES accounts(account_number) ON DELETE RESTRICT,
    CONSTRAINT chk_transaction_type CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_OUT', 'TRANSFER_IN')),
    CONSTRAINT chk_transaction_amount CHECK (amount > 0)
);
```

### Normalization Explanation
1.  **First Normal Form (1NF)**: All columns contain atomic (single-valued) values. There are no repeating groups or comma-separated lists of values. Every row is uniquely identifiable via a Primary Key (`id`, `account_number`, `transaction_id`).
2.  **Second Normal Form (2NF)**: It is in 1NF, and all non-key columns are fully functionally dependent on the entire Primary Key. Since our primary keys are single columns, partial dependency is mathematically impossible.
3.  **Third Normal Form (3NF)**: It is in 2NF, and no transitive dependency exists (non-key columns depend only on primary keys, not on other non-key columns). For instance, customer attributes (name, email) are kept in `customers`. The `accounts` table simply references the customer via `customer_id`. We do not duplicate customer information inside `accounts` or `transactions`.

---

## 6. Diagrams

### Entity Relationship (ER) Diagram

```mermaid
erDiagram
    CUSTOMERS ||--o{ ACCOUNTS : "owns"
    ACCOUNTS ||--o{ TRANSACTIONS : "logs"

    CUSTOMERS {
        int id PK
        varchar full_name
        varchar email UK
        varchar phone_number UK
        text address
        timestamp date_created
    }

    ACCOUNTS {
        varchar account_number PK
        int customer_id FK
        varchar account_type
        decimal balance
        timestamp created_date
        varchar status
    }

    TRANSACTIONS {
        int transaction_id PK
        varchar account_number FK
        varchar transaction_type
        decimal amount
        varchar description
        timestamp date_time
    }
```

### Class Diagram

```mermaid
classDiagram
    class Customer {
        -Integer id
        -String fullName
        -String email
        -String phoneNumber
        -String address
        -LocalDateTime dateCreated
    }

    class Account {
        <<abstract>>
        -String accountNumber
        -Integer customerId
        -AccountType accountType
        -double balance
        -LocalDateTime createdDate
        -AccountStatus status
        +deposit(amount)
        +withdraw(amount)
        +validateWithdrawal(amount)*
    }

    class SavingsAccount {
        +double MINIMUM_BALANCE = 100.0
        +validateWithdrawal(amount)
    }

    class CurrentAccount {
        +double OVERDRAFT_LIMIT = 1000.0
        +validateWithdrawal(amount)
    }

    class Transaction {
        -Integer transactionId
        -String accountNumber
        -TransactionType transactionType
        -double amount
        -String description
        -LocalDateTime dateTime
    }

    Account <|-- SavingsAccount
    Account <|-- CurrentAccount
    Customer "1" --o "*" Account
    Account "1" --o "*" Transaction
```

---

## 7. Software Engineering & SOLID Principles Applied

### 1. Object-Oriented Programming (OOP)
*   **Encapsulation**: Classes like `Customer` and `Account` declare their state variables as `private` and control access via `public` getter and setter methods.
*   **Inheritance**: `SavingsAccount` and `CurrentAccount` extend the abstract base class `Account`, inheriting common behaviors (`deposit`, getters) and parameters.
*   **Abstraction**: The base `Account` class is abstract, concealing internal detail and exposing an abstract method `validateWithdrawal(double amount)`.
*   **Polymorphism**: The `validateWithdrawal` method exhibits dynamic runtime polymorphism. At runtime, the JVM calls the overridden validation logic of either `SavingsAccount` (minimum balance check) or `CurrentAccount` (overdraft limit check) depending on the runtime type of the instance.

### 2. SOLID Principles
*   **Single Responsibility Principle (SRP)**: Each class has a single, focused reason to change. The `ConsoleUI` only handles standard keyboard interaction. The services focus on business checks. The DAOs execute database queries.
*   **Open/Closed Principle (OCP)**: The system is open for extension but closed for modification. If a new type of account (e.g., *FixedDepositAccount*) needs to be introduced, we can simply extend `Account` and implement a custom `validateWithdrawal` method without modifying `Account`, `SavingsAccount`, or `CurrentAccount`.
*   **Liskov Substitution Principle (LSP)**: Subclasses can fully replace their parent class without altering the behavior of the system. A method that operates on an `Account` reference can accept a `SavingsAccount` or a `CurrentAccount` and function correctly.
*   **Interface Segregation Principle (ISP)**: Separate, domain-specific DAO interfaces (`CustomerDAO`, `AccountDAO`, `TransactionDAO`) are created rather than one giant, bloated interface, keeping implementations focused.
*   **Dependency Inversion Principle (DIP)**: High-level services do not depend directly on low-level database implementations. Instead, services depend on the interfaces `CustomerDAO`, `AccountDAO`, and `TransactionDAO`, allowing us to swap the storage implementation (e.g., MySQL JDBC to in-memory) without changing business logic.

### 3. Software Development Life Cycle (SDLC)
*   **Requirements Gathering**: Identifying the bank features (e.g., customer profiling, savings/current differences, statement filters).
*   **Analysis**: Structuring validation inputs, modeling transactional boundaries (ACID properties), and choosing an appropriate database schema.
*   **Design**: Outlining UML structures, defining abstract class mappings, database normalization, and layered directory packages.
*   **Development**: Writing clean Java code using IDE compilation, configuring dependencies in Maven `pom.xml`, and managing connections.
*   **Testing**: Writing JUnit test cases to isolate balance calculations and pattern validations.
*   **Maintenance**: Ensuring database scripts run successfully, handling connection timeouts, and managing future extensions.

### 4. Agile Methodology Integration
The system development was simulated under an Agile framework. Below are the elements used:
*   **Product Backlog**: A categorized master checklist of items including Profile setups, Statement lookups, and JDBC configurations.
*   **Sprint Goals**: Sprint 1 aimed to establish schema layouts and entity CRUD. Sprint 2 implemented business services and CLI layouts. Sprint 3 integrated unit tests and readme guides.
*   **User Stories**:
    *   *As a Customer*, I want to transfer money so that I can send funds to another account.
    *   *As a Teller*, I want to search for customers by name so that I can pull up their records.
    *   *As a Branch Manager*, I want to generate administrative reports so that I can review total deposits and withdrawal trends.

---

## 8. Local Setup & Configuration

### Prerequisites
*   Java Development Kit (JDK) 17 or higher.
*   MySQL Server (v8.x or higher) running locally.
*   Apache Maven 3.x installed.

### Setup Instructions
1.  **Clone the Repository**:
    ```bash
    git clone https://github.com/yourusername/Bank-Management-System.git
    cd Bank-Management-System
    ```
2.  **Initialize the Database**:
    *   Open your MySQL client (Command Line, Workbench, etc.).
    *   Log in as `root` (or your configured user).
    *   Run the schema setup script located at [src/main/resources/db_schema.sql](file:///d:/Bank-Management-System/src/main/resources/db_schema.sql).
    ```sql
    SOURCE src/main/resources/db_schema.sql;
    ```
3.  **Configure Credentials**:
    *   Open [src/main/resources/db.properties](file:///d:/Bank-Management-System/src/main/resources/db.properties).
    *   Update the `db.user` and `db.password` properties if your local MySQL configuration differs from `root`/`root`.
4.  **Build and Compile**:
    ```bash
    mvn clean package
    ```
    This compiles the project, runs unit tests, and packages a runnable Fat JAR under the `target/` directory: `target/bank-management-system-1.0.0-jar-with-dependencies.jar`.
5.  **Run the Application Backend**:
    ```bash
    java -jar target/bank-management-system-1.0.0-jar-with-dependencies.jar
    ```
    *Note: This starts both the CLI console loop and the REST API server on port `8080` in the background.*

6.  **Run the React Frontend Dev Server**:
    *   Navigate to the `frontend/` directory:
        ```bash
        cd frontend
        ```
    *   Install dependencies:
        ```bash
        npm install
        ```
    *   Start the development server:
        ```bash
        npm run dev
        ```
    *   Open your browser and navigate to `http://localhost:5173` to interact with the high-fidelity admin dashboard. Vite will automatically proxy API calls from `/api/*` to the Java server at `http://localhost:8080/api/*`.

---

## 9. Interview Preparation: 25 Q&A

### Java & Object-Oriented Programming (OOP)
1.  **Q: What is the difference between an Abstract Class and an Interface? How does this project demonstrate it?**
    *   *A*: An abstract class can have state (instance variables) and concrete methods with implementation, while interfaces primarily define behavior (mostly abstract methods, though default and static methods are allowed in Java 8+). In this project, `Account` is an abstract class because all accounts share common properties (balance, account number, status) and concrete logic (like `deposit`), but need to enforce dynamic validation behavior via the abstract method `validateWithdrawal`.
2.  **Q: What is Method Overriding vs Method Overloading? Give examples from this project.**
    *   *A*: *Overriding* is dynamic (runtime) polymorphism where a subclass provides a specific implementation of a method defined in its superclass. E.g., `SavingsAccount` overrides `validateWithdrawal`. *Overloading* is static (compile-time) polymorphism where a class defines multiple methods with the same name but different signatures. E.g., in `AccountDAO`, `updateBalance` is overloaded: one takes a `Connection` (for transactions) and the other does not.
3.  **Q: How is Encapsulation achieved in your model classes?**
    *   *A*: Encapsulation hides class internals and protects data integrity. In `Customer` and `Account`, all fields are marked `private`. They can only be accessed or modified using `public` getters and setters, where we can apply validation rules (e.g., preventing negative balance settings directly).
4.  **Q: What is Liskov Substitution Principle (LSP) and how does this application adhere to it?**
    *   *A*: LSP states that objects of a superclass should be replaceable with objects of its subclasses without breaking application logic. In our code, `AccountService` and `TransactionService` work with `Account` objects. We can pass either a `SavingsAccount` or a `CurrentAccount` to the services, and the system executes correctly because both subclasses satisfy the behavioral expectations of `Account`.
5.  **Q: Why did you choose Java 17 over Java 8 for this project?**
    *   *A*: Java 17 is a Long-Term Support (LTS) version providing modern features like switch expressions, text blocks (which help with SQL layouts), the new Date/Time API (`java.time`), and improved performance. It demonstrates that the student keeps up with modern industry standards instead of outdated practices.

### JDBC & SQL Databases
6.  **Q: How do you handle database connection management? Why do we use try-with-resources?**
    *   *A*: Connection management is handled via the `DatabaseConnection` utility class using `DriverManager.getConnection()`. We wrap JDBC resources (`Connection`, `Statement`, `ResultSet`) in a `try-with-resources` block. Since these resources implement `AutoCloseable`, Java automatically closes them at the end of the block, preventing resource leaks (such as hanging database cursors or connection depletion).
7.  **Q: What is SQL Injection? How does your project prevent it?**
    *   *A*: SQL Injection is a vulnerability where an attacker embeds malicious SQL code into input fields, manipulating queries. We prevent this by using `PreparedStatement` instead of plain `Statement`. PreparedStatements precompile the SQL query outline on the server side and treat input values purely as parameters, preventing inputs from being executed as SQL command segments.
8.  **Q: What are Database Transactions? Explain the ACID properties with respect to your money transfer method.**
    *   *A*: A transaction is a unit of work that must succeed or fail as a single block. In `transfer()`, we ensure:
        *   **Atomicity**: Both debiting the sender and crediting the receiver succeed, or both are rolled back.
        *   **Consistency**: The database balances always match correct financial ledger states.
        *   **Isolation**: Other operations cannot view intermediate states during the transfer execution.
        *   **Durability**: Once `commit()` is executed, the changes are permanently stored on disk.
9.  **Q: Why did you choose JDBC over JPA/Hibernate for this academic project?**
    *   *A*: JDBC is the foundation of Java database connectivity. Understanding JDBC is crucial for grasping how SQL queries are actually sent, how connections are pooled, and how transactions are handled. JPA/Hibernate abstract these details away. In interviews, explaining manual connection management, prepared statements, and transactional commit/rollback steps demonstrates deep, fundamental technical knowledge, which is highly appreciated in entry-level engineering roles.
10. **Q: What is the role of `setAutoCommit(false)` in JDBC?**
    *   *A*: By default, JDBC connections are in auto-commit mode, meaning each individual SQL statement is committed instantly as a separate transaction. Setting `setAutoCommit(false)` grouping multiple statements (balance updates, log entries) into a single transaction boundary, which is only written permanently upon calling `commit()`.

### Database Design & Relational Tables
11. **Q: What are Foreign Keys and cascading actions? Why did you use `ON DELETE RESTRICT`?**
    *   *A*: A Foreign Key establishes a parent-child relationship between tables. We configured `ON DELETE RESTRICT` on `fk_account_customer` and `fk_transaction_account`. This prevents the deletion of a customer if they have existing bank accounts, and prevents deleting an account if it has transaction logs, preserving audit compliance and avoiding orphaned records.
12. **Q: What is database normalization? Explain the 3NF configuration of your database.**
    *   *A*: Normalization is the process of organizing database tables to reduce redundancy and improve data integrity. (Refer to Section 5 above for a step-by-step description of 1NF, 2NF, and 3NF configurations used).
13. **Q: What are indexes? How did you choose column indexes?**
    *   *A*: Indexes are data structures (typically B-Trees) that speed up search queries on tables at the cost of slight write overhead. We indexed `email` and `full_name` in `customers` because profile lookups and searches occur frequently. We also indexed `account_number` and `date_time` in `transactions` to ensure fast statement rendering and date filtering.
14. **Q: Why did you use DECIMAL instead of FLOAT or DOUBLE for the balance column?**
    *   *A*: `FLOAT` and `DOUBLE` are floating-point types representing numbers using binary approximations, which can lead to rounding errors in calculations (e.g., `0.1 + 0.2` yielding `0.30000000000000004`). The `DECIMAL(15,2)` type stores numbers as exact strings, avoiding any rounding discrepancies, which is mandatory for financial accuracy.
15. **Q: What is the difference between a Clustered and a Non-Clustered index?**
    *   *A*: A clustered index defines the physical order in which data is stored on disk (by default, the Primary Key). A non-clustered index is a separate structure containing pointer references back to the physical rows. In our database, the primary keys (like `id` or `account_number`) represent clustered index points, while `idx_customer_email` is a non-clustered index.

### Architecture & Design Decisions
16. **Q: Explain the Separation of Concerns in your project architecture.**
    *   *A*: The project separates concerns by layers: UI (`ConsoleUI`) only gathers keys and prints texts. Services (`AccountService`, etc.) execute business validation checks. DAOs (`AccountDAOImpl`) handle JDBC queries. Utilities manage connections. This means modifying the visual style (e.g., adding a GUI) does not impact business logic or database queries.
17. **Q: What is the Singleton Design Pattern? Where could it be applied in this project?**
    *   *A*: The Singleton pattern restricts class instantiation to a single object instance. It is applied to our configuration loading inside `DatabaseConnection` or could be used to instantiate services during startup in `Main`.
18. **Q: Why did you create custom exceptions instead of using standard Java exceptions?**
    *   *A*: Custom exceptions (like `InsufficientBalanceException`) make the code self-documenting and allow the UI layer to catch specific business errors and display clear, user-friendly responses instead of generic, confusing error messages.
19. **Q: What is the difference between checked and unchecked exceptions? Give examples from your code.**
    *   *A*: Checked exceptions (inheriting from `Exception`) must be declared in method signatures or handled via try-catch blocks at compile time (e.g., `AccountNotFoundException`). Unchecked exceptions (inheriting from `RuntimeException`) do not force compile-time checks (e.g., `DatabaseException`). We wrap JDBC SQLExceptions in unchecked `DatabaseException` to prevent database-specific details from cluttering service interface signatures.
20. **Q: How does the application handle unique account number generation without collision?**
    *   *A*: `AccountNumberGenerator` creates a 12-digit string starting with type-specific prefixes (`1001` or `1002`) followed by 8 random digits. In `AccountService`, we run a loop that checks the database for existence. If it exists, it continues generating until it finds an unused number.

### SDLC, Agile, Git & GitHub
21. **Q: What is Agile Scrum? What is a Product Backlog?**
    *   *A*: Agile Scrum is an iterative software development methodology. A Product Backlog is a prioritized list of user stories, features, and tasks representing all the work needed to build the product.
22. **Q: How did you design a branching strategy for your version control?**
    *   *A*: We used the **Git Flow** strategy. The `main` branch holds stable production code. The `develop` branch aggregates features. Developers work on separate task branches (e.g., `feature/customer-crud` or `feature/money-transfer`) and merge them back to `develop` via Pull Requests after review.
23. **Q: Why is Maven used in this project?**
    *   *A*: Maven manages project dependencies, compiler parameters, and builds packaging. Rather than manually importing JAR files (like the MySQL JDBC driver), we declare them in `pom.xml`, and Maven automatically resolves and downloads them.
24. **Q: What is unit testing? What framework did you use?**
    *   *A*: Unit testing validates that small, isolated pieces of code (units) function correctly. We used **JUnit 5** to test that the minimum balance calculation of `SavingsAccount` and overdraft rules of `CurrentAccount` operate correctly in isolation.
25. **Q: If you were to scale this application to the cloud, what technologies would you introduce next?**
    *   *A*: To scale this application, I would migrate it to a Spring Boot REST API backend with a React web frontend, integrate HikariCP for connection pooling, run it inside Docker containers for deployment portability, and use Spring Security with JWT for secure user authentication.

---

## 10. Resume Optimization: Project Bullet Points

Add these bullet points to your resume to showcase your work:

*   **Designed and implemented** a complete console-based Bank Management System using Java 17, JDBC, and MySQL, applying a clean **layered architecture** to decouple the UI, business validation, and data persistence layers.
*   **Engineered** a type-safe account hierarchy using abstract classes, enums, and dynamic runtime **polymorphism** to enforce distinct withdrawal limits for Savings (minimum balance constraints) and Current (overdraft limits) accounts.
*   **Implemented robust database transaction boundaries** (`Connection.setAutoCommit(false)`) to guarantee atomic fund transfers, ensuring ACID compliance and automating rollbacks in case of query failures.
*   **Designed a normalized relational schema (3NF)** with strict constraint indexes and foreign key references, utilizing raw JDBC `PreparedStatements` to protect the system against SQL Injection vulnerabilities.
*   **Wrote unit test cases using JUnit 5** to validate account withdrawal logic, regular expression email/phone validators, and transaction logging, achieving reliable code quality and system stability.
*   **Managed database connections cleanly** using Java's `try-with-resources` statement to ensure resource cleanup, avoiding JDBC cursor leaks and connection starvation bugs.
