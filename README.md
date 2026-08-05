# Bank Management System

A full-stack banking application built with **Java 17**, **JDBC**, **MySQL**, and a **React** frontend. Designed to demonstrate clean layered architecture, ACID-compliant transactions, polymorphic account rules, and REST API integration — ideal for interview discussions around Java fundamentals, database design, and full-stack development.

---

## Overview

The Bank Management System simulates core retail banking operations. Customers can be created, accounts can be opened (Savings or Current), and money can be deposited, withdrawn, or transferred between accounts — all with proper validation, transaction logging, and database integrity.

The backend runs a dual interface: an interactive **Console CLI** for direct terminal use, and a **REST API** (via Java's built-in `HttpServer`) for web clients. A **React + TypeScript** frontend provides a dark-themed admin dashboard that communicates with the REST API.

This project was built with a focus on **clean code**, **SOLID principles**, and **production-quality patterns** — no frameworks, just pure Java and modern JavaScript.

---

## Features

- **Customer Management** — Create, update, delete, and search customer profiles
- **Account Management** — Open Savings or Current accounts with auto-generated 12-digit account numbers
- **Deposits & Withdrawals** — Type-safe validation per account rules
- **Polymorphic Balance Rules**
  - Savings Account: Minimum balance of \$100 enforced
  - Current Account: Overdraft up to \$1,000 allowed
- **Atomic Fund Transfer** — ACID-compliant money transfer using JDBC transaction boundaries (`commit` / `rollback`)
- **Transaction History** — View by account, by date range, or latest 10 transactions
- **System Reports** — Aggregate financial summaries (total customers, accounts, deposit/withdrawal volumes)
- **REST API** — All operations exposed via HTTP endpoints on port 8080
- **React Dashboard** — Dark-themed admin UI with role-based access (Admin / Teller)

---

## Tech Stack

### Backend

| Technology | Purpose |
|---|---|
| Java 17 | Language (records, sealed classes-ready, modern APIs) |
| JDBC | Database connectivity with `PreparedStatement` |
| `com.sun.net.httpserver.HttpServer` | Lightweight REST API server (no Spring Boot) |
| Maven | Build tool and dependency management |
| JUnit 5 | Unit testing (7 tests covering account rules and validation) |

### Frontend

| Technology | Purpose |
|---|---|
| React 18 | UI framework |
| TypeScript | Type-safe JavaScript (strict mode) |
| Vite 5 | Build tool and dev server |
| lucide-react | Icon library |
| CSS | Custom dark-theme design (glassmorphism, no framework) |

### Database

| Technology | Purpose |
|---|---|
| MySQL 8.x | Relational database |
| JDBC | Direct SQL execution (no ORM) |

---

## Architecture

```
┌─────────────────────────────────────────────┐
│           React Frontend (Vite)             │
│            Port 5173 (dev)                  │
│        proxy: /api → localhost:8080         │
└──────────────────┬──────────────────────────┘
                   │ HTTP (JSON)
                   ▼
┌─────────────────────────────────────────────┐
│         Java HttpServer (REST API)          │
│              Port 8080                      │
│   ┌─────────────────────────────────────┐   │
│   │        ConsoleUI (CLI menu)          │   │
│   └─────────────────────────────────────┘   │
└──────────────────┬──────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────┐
│           Service Layer                     │
│   CustomerService │ AccountService │        │
│   TransactionService                        │
│   (business logic + validation)             │
└──────────────────┬──────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────┐
│  DAO Layer (Interfaces + JDBC Impls)        │
│  CustomerDAO │ AccountDAO │ TransactionDAO  │
│  (PreparedStatement + ResultSet mapping)    │
└──────────────────┬──────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────┐
│            MySQL Database (bank_db)         │
│  customers │ accounts │ transactions        │
│  (3NF Normalized, Foreign Keys, Indexes)    │
└─────────────────────────────────────────────┘
```

### Layered Design

| Layer | Responsibility |
|---|---|
| **Controller** (`http`, `ui`) | HTTP endpoints and CLI menu (no business logic) |
| **Service** | Validation, business rules, transaction management |
| **DAO** (interface) | Data access contract (decouples service from SQL) |
| **DAO Impl** | JDBC queries, `PreparedStatement`, `ResultSet` mapping |
| **Model** | Domain entities (`Customer`, `Account`, `Transaction`), enums |
| **Util** | DB connection, JSON serialization, validation regex, account number generation |

---

## Database

### Schema (3NF Normalized)

```
customers
├── id             INT          PK AUTO_INCREMENT
├── full_name      VARCHAR(100) NOT NULL
├── email          VARCHAR(100) UNIQUE NOT NULL
├── phone_number   VARCHAR(20)  NOT NULL
├── address        TEXT
└── date_created   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP

accounts
├── account_number VARCHAR(12)  PK
├── customer_id    INT          FK → customers(id) ON DELETE RESTRICT
├── account_type   VARCHAR(10)  CHECK ('SAVINGS', 'CURRENT')
├── balance        DECIMAL(15,2) NOT NULL DEFAULT 0.00
├── created_date   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
└── status         VARCHAR(10)  CHECK ('ACTIVE', 'CLOSED') DEFAULT 'ACTIVE'

transactions
├── transaction_id    INT          PK AUTO_INCREMENT
├── account_number    VARCHAR(12)  FK → accounts(account_number) ON DELETE RESTRICT
├── transaction_type  VARCHAR(20)  CHECK ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_OUT', 'TRANSFER_IN')
├── amount            DECIMAL(15,2) NOT NULL
├── description       VARCHAR(255)
└── date_time         TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
```

### Relationships

- **1 Customer : N Accounts** — One customer can hold multiple accounts
- **1 Account : N Transactions** — Every action on an account is logged
- `DECIMAL(15,2)` used for all monetary values (exact precision, no floating-point rounding errors)
- `ON DELETE RESTRICT` prevents accidental deletion of customers or accounts with history

### JDBC Transactions (ACID)

Fund transfers use manual transaction control:

```java
connection.setAutoCommit(false);
// 1. Debit sender
// 2. Credit receiver
// 3. Log TRANSFER_OUT
// 4. Log TRANSFER_IN
connection.commit();  // all or nothing
// on error → connection.rollback();
```

---

## REST APIs

All endpoints are prefixed with `/api` and return JSON.

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| `POST` | `/api/customers` | Create a customer | — |
| `GET` | `/api/customers` | List all customers | — |
| `GET` | `/api/customers?name=` | Search customers by name | — |
| `POST` | `/api/accounts` | Open a Savings/Current account | — |
| `GET` | `/api/accounts` | List all accounts | — |
| `GET` | `/api/accounts?customerId=` | Filter accounts by customer | — |
| `POST` | `/api/transactions/deposit` | Deposit funds | — |
| `POST` | `/api/transactions/withdraw` | Withdraw funds | — |
| `POST` | `/api/transactions/transfer` | Transfer between accounts | ADMIN |
| `GET` | `/api/transactions/history` | All transactions | — |
| `GET` | `/api/transactions/history?accountNumber=` | Transactions for an account | — |
| `GET` | `/api/reports` | Aggregate financial report | ADMIN |

---

## Project Structure

```
bank-management-system/
│
├── pom.xml                          # Maven build (Java 17, MySQL connector, JUnit 5)
├── README.md
├── .gitignore
│
├── src/main/java/com/bank/
│   ├── Main.java                   # Entry point
│   ├── model/                      # Domain classes & enums (8 files)
│   ├── dao/                        # DAO interfaces + JDBC implementations (6 files)
│   ├── service/                    # Business logic (3 files)
│   ├── http/                       # HTTP server + REST endpoint handlers (1 file)
│   ├── ui/                         # Console CLI (1 file)
│   ├── util/                       # DB connection, JSON, validation, menu (6 files)
│   └── exception/                  # Custom exceptions (5 files)
│
├── src/main/resources/
│   ├── db.properties               # MySQL connection configuration
│   └── db_schema.sql               # DDL + seed data
│
├── src/test/java/com/bank/
│   ├── model/AccountTest.java      # Polymorphic withdrawal rule tests
│   └── util/ValidationUtilTest.java # Input validation tests
│
└── frontend/
    ├── index.html
    ├── package.json
    ├── tsconfig.json
    ├── vite.config.ts
    └── src/
        ├── main.tsx                # React entry point
        ├── App.tsx                 # Root component
        ├── index.css               # Dark-theme stylesheet
        └── components/             # 6 React components
            ├── Sidebar.tsx
            ├── Overview.tsx
            ├── Customers.tsx
            ├── Accounts.tsx
            ├── Transactions.tsx
            └── Statements.tsx
```

---

## How to Run

### Prerequisites

- Java Development Kit (JDK) **17+**
- MySQL Server **8.x** running on `localhost:3306`
- Apache Maven **3.x**
- Node.js **18+** (for frontend)

### Backend

```bash
# 1. Configure database credentials
#    Prefer environment variables:
#      DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD
#    Or create a git-ignored db.local.properties in the project root:
#      db.host=localhost / db.port=3306 / db.name=bank_db / db.user=root / db.password=...
#    (src/main/resources/db.properties contains placeholders only — never real passwords)

# 2. Build the project
mvn clean package

# 3a. Run interactively (starts HTTP server on port 8080 + Console CLI)
java -jar target/bank-management-system-1.0.0-jar-with-dependencies.jar

# 3b. Run headless / server-only (recommended for deployment)
java -jar target/bank-management-system-1.0.0-jar-with-dependencies.jar --server-only
#     or:  APP_MODE=server java -jar target/...-jar-with-dependencies.jar
```

The application will automatically:
- Create the `bank_db` database if it does not exist
- Execute the schema and seed data from `db_schema.sql`
- Start the REST API on `http://localhost:8080` (or the `PORT` environment variable)
- Launch the interactive Console CLI (skipped in server-only mode)

> See **[docs/DEPLOYMENT.md](docs/DEPLOYMENT.md)** for the full production/deployment guide.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173` in your browser. The Vite dev server proxies `/api/*` requests to the Java backend on port 8080.

---

## Screenshots

> Place screenshots here after running the application.

### Dashboard Overview
```
[Screenshot: Dashboard showing stats cards for customers, accounts, deposits, transactions]
```

### Customer Management
```
[Screenshot: Customer creation form and list table]
```

### Account Management
```
[Screenshot: Account opening form and accounts list with balances]
```

### Transactions
```
[Screenshot: Deposit, Withdraw, and Transfer forms]
```

### Fund Transfer
```
[Screenshot: Successful atomic transfer with balance update]
```

### Transaction History
```
[Screenshot: Account statement with transaction log table]
```

---

## Testing

```bash
# Run all unit tests
mvn test
```

**7 tests** covering:
- SavingsAccount minimum balance enforcement
- CurrentAccount overdraft limit enforcement
- Negative/zero amount rejection
- Closed account restrictions
- Name, email, and phone validation

---

## Future Improvements

- **Spring Boot migration** — Replace manual DI and HttpServer with Spring Boot for production-grade REST APIs
- **JWT Authentication** — Secure endpoints with token-based auth and user roles
- **Docker Compose** — Containerize the MySQL database alongside the app for one-command deployment (a single-service `Dockerfile` is already provided)
- **HikariCP Connection Pooling** — Replace single `DriverManager.getConnection()` with a production connection pool
- **Logging** — Add SLF4J + Logback for structured logging with log levels and rotation
- **CI/CD** — GitHub Actions for automated testing and deployment
- **Swagger / OpenAPI** — Auto-generated API documentation
- **Pagination** — Add pagination to list endpoints for scalability
- **Unit Test Coverage** — Add Mockito-based service layer tests and Testcontainers for DAO integration tests

---

## License

This project is for educational and portfolio purposes.