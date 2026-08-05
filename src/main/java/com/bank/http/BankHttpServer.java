package com.bank.http;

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
import com.bank.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Built-in zero-dependency Java HTTP Server.
 * Hosts REST API endpoints and serves the built static UI (HTML, CSS, JS) from the
 * 'frontend' directory (preferring the production build at 'frontend/dist').
 * Explaining raw HttpServer in interviews proves deep grasp of Java networking and HTTP principles.
 */
public class BankHttpServer {

    private static final int DEFAULT_PORT = 8080;

    private static final String FRONTEND_DEV_DIR = "frontend";
    private static final String FRONTEND_BUILD_DIR = "frontend" + File.separator + "dist";

    private static HttpServer server;
    private static CustomerService customerService;
    private static AccountService accountService;
    private static TransactionService transactionService;

    /**
     * Listening port: uses the hosting platform's PORT environment variable when set,
     * otherwise falls back to the default development port 8080.
     */
    private static final int PORT = resolvePort();

    /**
     * Frontend directory that actually exists: the production build ('frontend/dist')
     * when present, otherwise the raw source ('frontend') for local development.
     */
    private static final String FRONTEND_DIR = resolveFrontendDir();

    /**
     * Allowed CORS origin. When FRONTEND_URL is set, only that origin is allowed;
     * otherwise the Vite dev server origin (http://localhost:5173) is allowed for
     * local development. Same-origin requests never need CORS.
     */
    private static final String FRONTEND_URL = System.getenv("FRONTEND_URL");

    private BankHttpServer() {}

    private static int resolvePort() {
        String portEnv = System.getenv("PORT");
        if (portEnv != null && !portEnv.trim().isEmpty()) {
            try {
                int port = Integer.parseInt(portEnv.trim());
                if (port > 0 && port <= 65535) {
                    System.out.println("[HTTP SERVER] Using PORT environment variable: " + port);
                    return port;
                }
                System.err.println("[HTTP SERVER WARN] Invalid PORT value '" + portEnv
                        + "'. Falling back to default port " + DEFAULT_PORT + ".");
            } catch (NumberFormatException e) {
                System.err.println("[HTTP SERVER WARN] Invalid PORT value '" + portEnv
                        + "'. Falling back to default port " + DEFAULT_PORT + ".");
            }
        }
        return DEFAULT_PORT;
    }

    private static String resolveFrontendDir() {
        Path dist = Paths.get(FRONTEND_BUILD_DIR);
        if (Files.isDirectory(dist)) {
            System.out.println("[HTTP SERVER] Serving built frontend from: " + dist.toAbsolutePath());
            return FRONTEND_BUILD_DIR;
        }
        return FRONTEND_DEV_DIR;
    }

    /**
     * Bootstraps and starts the HTTP server in a background daemon thread.
     */
    public static void startServer(CustomerService custService, AccountService accService, TransactionService txnService) {
        customerService = custService;
        accountService = accService;
        transactionService = txnService;

        try {
            // Bind to the wildcard address so containers/hosts can reach the server
            server = HttpServer.create(new InetSocketAddress(PORT), 0);

            // 1. API Endpoint Mappings
            server.createContext("/api/reports", new ReportsHandler());
            server.createContext("/api/customers", new CustomersHandler());
            server.createContext("/api/accounts", new AccountsHandler());
            server.createContext("/api/transactions/deposit", new DepositHandler());
            server.createContext("/api/transactions/withdraw", new WithdrawHandler());
            server.createContext("/api/transactions/transfer", new TransferHandler());
            server.createContext("/api/transactions/history", new HistoryHandler());

            // 2. Static File UI Mapping
            server.createContext("/", new StaticFileHandler());

            // Run on a separate executor thread so it doesn't block the console UI
            server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
            server.start();
            System.out.println("\n[HTTP SERVER] Running successfully. Open: http://localhost:" + PORT + "/ in your browser.\n");

        } catch (IOException e) {
            System.err.println("[HTTP SERVER ERROR] Failed to start HTTP server: " + e.getMessage());
        }
    }

    /**
     * Halts the running web server.
     */
    public static void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    /**
     * Helper: Configure CORS headers and answer preflight OPTIONS requests.
     * CORS headers are only emitted for browsers that actually send an Origin header.
     */
    private static void handleCorsAndOptions(HttpExchange exchange) throws IOException {
        String origin = exchange.getRequestHeaders().getFirst("Origin");
        if (origin != null && !origin.isEmpty() && isAllowedOrigin(origin)) {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", origin);
            exchange.getResponseHeaders().set("Vary", "Origin");
        }
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, X-User-Role");
        exchange.getResponseHeaders().set("Access-Control-Max-Age", "86400");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1); // 204 No Content for preflight OPTIONS
            exchange.close();
        }
    }

    private static boolean isAllowedOrigin(String origin) {
        if (FRONTEND_URL != null && !FRONTEND_URL.trim().isEmpty()) {
            // Production: only the explicitly configured frontend origin is allowed.
            return origin.equalsIgnoreCase(FRONTEND_URL.trim());
        }
        // Development default: allow the Vite dev server.
        return origin.startsWith("http://localhost:5173") || origin.startsWith("http://127.0.0.1:5173");
    }

    // Helper: Read request body
    private static String readBody(HttpExchange exchange) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {
            return reader.lines().collect(Collectors.joining("\n"));
        }
    }

    // Helper: Send JSON response
    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    // Helper: Send Error Response
    private static void sendError(HttpExchange exchange, int status, String errMsg) throws IOException {
        String json = String.format("{\"error\":\"%s\"}", errMsg.replace("\"", "\\\""));
        sendJson(exchange, status, json);
    }

    // Helper: Send a static file with the given content type
    private static void sendFile(HttpExchange exchange, File file, String contentType) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Cache-Control", "no-cache");
        exchange.sendResponseHeaders(200, file.length());
        try (OutputStream os = exchange.getResponseBody();
             FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
        }
    }

    private static String contentTypeFor(String path) {
        String lower = path.toLowerCase();
        if (lower.endsWith(".html") || lower.endsWith(".htm")) return "text/html; charset=utf-8";
        if (lower.endsWith(".css")) return "text/css; charset=utf-8";
        if (lower.endsWith(".js") || lower.endsWith(".mjs")) return "application/javascript; charset=utf-8";
        if (lower.endsWith(".json") || lower.endsWith(".map")) return "application/json; charset=utf-8";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".webp")) return "image/webp";
        if (lower.endsWith(".ico")) return "image/x-icon";
        if (lower.endsWith(".woff")) return "font/woff";
        if (lower.endsWith(".woff2")) return "font/woff2";
        if (lower.endsWith(".ttf")) return "font/ttf";
        if (lower.endsWith(".wasm")) return "application/wasm";
        if (lower.endsWith(".txt")) return "text/plain; charset=utf-8";
        return "application/octet-stream";
    }

    private static boolean hasFileExtension(String path) {
        String name = path.substring(path.lastIndexOf('/') + 1);
        return name.contains(".");
    }

    // --- HANDLERS ---

    // 1. Static Files Handler (serves index.html, built assets, favicons)
    private static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            if (!"GET".equalsIgnoreCase(method) && !"HEAD".equalsIgnoreCase(method)) {
                sendError(exchange, 405, "Method Not Allowed");
                return;
            }

            String path = exchange.getRequestURI().getPath();

            // Guard against path traversal
            if (path.contains("..") || path.contains("\\")) {
                sendError(exchange, 400, "Bad Request");
                return;
            }

            if (path.equals("/")) {
                path = "/index.html";
            }

            // Resolve file location relative to the served frontend directory
            File file = new File(FRONTEND_DIR + path);

            if (!file.exists() || file.isDirectory()) {
                // Serve the SVG favicon under the legacy /favicon.ico name so browsers
                // that still probe for it do not produce a 404 in the console.
                if (path.equals("/favicon.ico")) {
                    File svgFavicon = new File(FRONTEND_DIR + "/favicon.svg");
                    if (svgFavicon.exists()) {
                        sendFile(exchange, svgFavicon, "image/x-icon");
                        return;
                    }
                }
                // SPA fallback: unknown non-asset routes render the single page app.
                if (!hasFileExtension(path)) {
                    File index = new File(FRONTEND_DIR + "/index.html");
                    if (index.exists()) {
                        sendFile(exchange, index, "text/html; charset=utf-8");
                        return;
                    }
                }
                String res = "404 Not Found - Static File missing at: " + file.getAbsolutePath();
                exchange.sendResponseHeaders(404, res.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(res.getBytes());
                }
                return;
            }

            sendFile(exchange, file, contentTypeFor(path));
        }
    }

    // 2. Reports Handler
    private static class ReportsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            handleCorsAndOptions(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) return;

            // Enforce RBAC: Requires ADMIN role
            String role = exchange.getRequestHeaders().getFirst("X-User-Role");
            if (role == null || !role.equalsIgnoreCase("ADMIN")) {
                sendError(exchange, 403, "Access Denied: Requires ADMIN privileges.");
                return;
            }

            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                try {
                    Map<String, Object> report = transactionService.getSystemReport();
                    sendJson(exchange, 200, JsonUtil.mapToJson(report));
                } catch (Exception e) {
                    sendError(exchange, 500, "Failed to compile reports: " + e.getMessage());
                }
            } else {
                sendError(exchange, 405, "Method Not Allowed");
            }
        }
    }

    // 3. Customers Handler (GET list, POST create)
    private static class CustomersHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            handleCorsAndOptions(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) return;

            String method = exchange.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                try {
                    // Check search query parameter (e.g. /api/customers?name=aarav)
                    String query = exchange.getRequestURI().getQuery();
                    if (query != null && query.startsWith("name=")) {
                        String name = query.split("=")[1];
                        name = java.net.URLDecoder.decode(name, StandardCharsets.UTF_8.name());
                        List<Customer> list = customerService.searchCustomersByName(name);
                        sendJson(exchange, 200, JsonUtil.customerListToJson(list));
                    } else {
                        List<Customer> list = customerService.getAllCustomers();
                        sendJson(exchange, 200, JsonUtil.customerListToJson(list));
                    }
                } catch (Exception e) {
                    sendError(exchange, 500, e.getMessage());
                }
            } else if ("POST".equalsIgnoreCase(method)) {
                try {
                    String json = readBody(exchange);
                    String fullName = JsonUtil.getJsonValue(json, "fullName");
                    String email = JsonUtil.getJsonValue(json, "email");
                    String phoneNumber = JsonUtil.getJsonValue(json, "phoneNumber");
                    String address = JsonUtil.getJsonValue(json, "address");

                    Customer created = customerService.registerCustomer(fullName, email, phoneNumber, address);
                    sendJson(exchange, 201, JsonUtil.toJson(created));
                } catch (IllegalArgumentException e) {
                    sendError(exchange, 400, "Validation failed: " + e.getMessage());
                } catch (Exception e) {
                    sendError(exchange, 500, e.getMessage());
                }
            } else {
                sendError(exchange, 405, "Method Not Allowed");
            }
        }
    }

    // 4. Accounts Handler (GET lists, POST opens)
    private static class AccountsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            handleCorsAndOptions(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) return;

            String method = exchange.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                try {
                    String query = exchange.getRequestURI().getQuery();
                    if (query != null && query.startsWith("customerId=")) {
                        int customerId = Integer.parseInt(query.split("=")[1]);
                        List<Account> list = accountService.getAccountsByCustomer(customerId);
                        sendJson(exchange, 200, JsonUtil.accountListToJson(list));
                    } else {
                        List<Account> list = accountService.getAllAccounts();
                        sendJson(exchange, 200, JsonUtil.accountListToJson(list));
                    }
                } catch (CustomerNotFoundException e) {
                    sendError(exchange, 404, e.getMessage());
                } catch (Exception e) {
                    sendError(exchange, 500, e.getMessage());
                }
            } else if ("POST".equalsIgnoreCase(method)) {
                try {
                    String json = readBody(exchange);
                    int customerId = Integer.parseInt(JsonUtil.getJsonValue(json, "customerId"));
                    String typeStr = JsonUtil.getJsonValue(json, "accountType");
                    double initialDeposit = Double.parseDouble(JsonUtil.getJsonValue(json, "initialDeposit"));

                    Account created;
                    if ("SAVINGS".equalsIgnoreCase(typeStr)) {
                        created = accountService.openSavingsAccount(customerId, initialDeposit);
                    } else if ("CURRENT".equalsIgnoreCase(typeStr)) {
                        created = accountService.openCurrentAccount(customerId, initialDeposit);
                    } else {
                        sendError(exchange, 400, "Invalid account type. Use 'SAVINGS' or 'CURRENT'.");
                        return;
                    }
                    sendJson(exchange, 201, JsonUtil.toJson(created));
                } catch (CustomerNotFoundException e) {
                    sendError(exchange, 404, e.getMessage());
                } catch (InsufficientBalanceException | InvalidAmountException e) {
                    sendError(exchange, 400, e.getMessage());
                } catch (Exception e) {
                    sendError(exchange, 500, e.getMessage());
                }
            } else {
                sendError(exchange, 405, "Method Not Allowed");
            }
        }
    }

    // 5. Deposit Handler
    private static class DepositHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            handleCorsAndOptions(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) return;

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                try {
                    String json = readBody(exchange);
                    String accNum = JsonUtil.getJsonValue(json, "accountNumber");
                    double amount = Double.parseDouble(JsonUtil.getJsonValue(json, "amount"));

                    transactionService.deposit(accNum, amount);
                    sendJson(exchange, 200, "{\"success\":true,\"message\":\"Successfully deposited money\"}");
                } catch (AccountNotFoundException e) {
                    sendError(exchange, 404, e.getMessage());
                } catch (InvalidAmountException | IllegalStateException e) {
                    sendError(exchange, 400, e.getMessage());
                } catch (Exception e) {
                    sendError(exchange, 500, e.getMessage());
                }
            } else {
                sendError(exchange, 405, "Method Not Allowed");
            }
        }
    }

    // 6. Withdraw Handler
    private static class WithdrawHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            handleCorsAndOptions(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) return;

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                try {
                    String json = readBody(exchange);
                    String accNum = JsonUtil.getJsonValue(json, "accountNumber");
                    double amount = Double.parseDouble(JsonUtil.getJsonValue(json, "amount"));

                    transactionService.withdraw(accNum, amount);
                    sendJson(exchange, 200, "{\"success\":true,\"message\":\"Successfully withdrew money\"}");
                } catch (AccountNotFoundException e) {
                    sendError(exchange, 404, e.getMessage());
                } catch (InsufficientBalanceException | InvalidAmountException | IllegalStateException e) {
                    sendError(exchange, 400, e.getMessage());
                } catch (Exception e) {
                    sendError(exchange, 500, e.getMessage());
                }
            } else {
                sendError(exchange, 405, "Method Not Allowed");
            }
        }
    }

    // 7. Transfer Handler
    private static class TransferHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            handleCorsAndOptions(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) return;

            // Enforce RBAC: Requires ADMIN role
            String role = exchange.getRequestHeaders().getFirst("X-User-Role");
            if (role == null || !role.equalsIgnoreCase("ADMIN")) {
                sendError(exchange, 403, "Access Denied: Requires ADMIN privileges.");
                return;
            }

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                try {
                    String json = readBody(exchange);
                    String senderNum = JsonUtil.getJsonValue(json, "senderAccountNumber");
                    String receiverNum = JsonUtil.getJsonValue(json, "receiverAccountNumber");
                    double amount = Double.parseDouble(JsonUtil.getJsonValue(json, "amount"));

                    transactionService.transfer(senderNum, receiverNum, amount);
                    sendJson(exchange, 200, "{\"success\":true,\"message\":\"Transfer completed atomically\"}");
                } catch (AccountNotFoundException e) {
                    sendError(exchange, 404, e.getMessage());
                } catch (InsufficientBalanceException | InvalidAmountException | IllegalArgumentException | IllegalStateException e) {
                    sendError(exchange, 400, e.getMessage());
                } catch (Exception e) {
                    sendError(exchange, 500, e.getMessage());
                }
            } else {
                sendError(exchange, 405, "Method Not Allowed");
            }
        }
    }

    // 8. History Handler
    private static class HistoryHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            handleCorsAndOptions(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) return;

            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                try {
                    String query = exchange.getRequestURI().getQuery();
                    if (query != null && query.startsWith("accountNumber=")) {
                        String accNum = query.split("=")[1];
                        List<Transaction> list = transactionService.getTransactionHistory(accNum);
                        sendJson(exchange, 200, JsonUtil.transactionListToJson(list));
                    } else {
                        // If no account specified, fetch all transactions globally for the dashboard
                        List<Transaction> list = transactionService.getAllTransactions();
                        sendJson(exchange, 200, JsonUtil.transactionListToJson(list));
                    }
                } catch (AccountNotFoundException e) {
                    sendError(exchange, 404, e.getMessage());
                } catch (Exception e) {
                    sendError(exchange, 500, e.getMessage());
                }
            } else {
                sendError(exchange, 405, "Method Not Allowed");
            }
        }
    }
}
