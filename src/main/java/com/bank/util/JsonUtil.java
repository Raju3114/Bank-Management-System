package com.bank.util;

import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.model.Transaction;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Lightweight utility class to serialize domain models to JSON strings
 * and extract parameters from JSON payloads using Regular Expressions.
 * Avoids third-party dependencies (Jackson/Gson) to maintain a zero-dependency project structure.
 */
public class JsonUtil {

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private JsonUtil() {}

    /**
     * Extracts a string value for a given key from a flat JSON string.
     */
    public static String getJsonValue(String json, String key) {
        if (json == null || json.trim().isEmpty()) {
            return "";
        }
        // Match string values: "key": "value"
        String stringPattern = "\"" + key + "\"\\s*:\\s*\"([^\"]*)\"";
        Pattern p1 = Pattern.compile(stringPattern);
        Matcher m1 = p1.matcher(json);
        if (m1.find()) {
            return m1.group(1);
        }

        // Match numeric/boolean values: "key": 100.0 or "key": true
        String numPattern = "\"" + key + "\"\\s*:\\s*([^,\\s}]+)";
        Pattern p2 = Pattern.compile(numPattern);
        Matcher m2 = p2.matcher(json);
        if (m2.find()) {
            return m2.group(1).trim();
        }

        return "";
    }

    /**
     * Serializes a Customer object to JSON.
     */
    public static String toJson(Customer c) {
        if (c == null) return "null";
        return String.format(
            "{\"id\":%d,\"fullName\":\"%s\",\"email\":\"%s\",\"phoneNumber\":\"%s\",\"address\":\"%s\",\"dateCreated\":\"%s\"}",
            c.getId(),
            escapeJson(c.getFullName()),
            escapeJson(c.getEmail()),
            escapeJson(c.getPhoneNumber()),
            escapeJson(c.getAddress()),
            c.getDateCreated().format(formatter)
        );
    }

    /**
     * Serializes an Account object to JSON.
     */
    public static String toJson(Account a) {
        if (a == null) return "null";
        return String.format(
            "{\"accountNumber\":\"%s\",\"customerId\":%d,\"accountType\":\"%s\",\"balance\":%.2f,\"createdDate\":\"%s\",\"status\":\"%s\"}",
            a.getAccountNumber(),
            a.getCustomerId(),
            a.getAccountType().name(),
            a.getBalance(),
            a.getCreatedDate().format(formatter),
            a.getStatus().name()
        );
    }

    /**
     * Serializes a Transaction object to JSON.
     */
    public static String toJson(Transaction t) {
        if (t == null) return "null";
        return String.format(
            "{\"transactionId\":%d,\"accountNumber\":\"%s\",\"transactionType\":\"%s\",\"amount\":%.2f,\"description\":\"%s\",\"dateTime\":\"%s\"}",
            t.getTransactionId(),
            t.getAccountNumber(),
            t.getTransactionType().name(),
            t.getAmount(),
            escapeJson(t.getDescription()),
            t.getDateTime().format(formatter)
        );
    }

    /**
     * Serializes a list of Customers to JSON.
     */
    public static String customerListToJson(List<Customer> list) {
        return "[" + list.stream().map(JsonUtil::toJson).collect(Collectors.joining(",")) + "]";
    }

    /**
     * Serializes a list of Accounts to JSON.
     */
    public static String accountListToJson(List<Account> list) {
        return "[" + list.stream().map(JsonUtil::toJson).collect(Collectors.joining(",")) + "]";
    }

    /**
     * Serializes a list of Transactions to JSON.
     */
    public static String transactionListToJson(List<Transaction> list) {
        return "[" + list.stream().map(JsonUtil::toJson).collect(Collectors.joining(",")) + "]";
    }

    /**
     * Serializes a flat Map of report statistics to JSON.
     */
    public static String mapToJson(Map<String, Object> map) {
        return "{" + map.entrySet().stream()
                .map(e -> {
                    String valueStr;
                    if (e.getValue() instanceof Number) {
                        valueStr = String.valueOf(e.getValue());
                    } else if (e.getValue() instanceof Boolean) {
                        valueStr = String.valueOf(e.getValue());
                    } else {
                        valueStr = "\"" + escapeJson(String.valueOf(e.getValue())) + "\"";
                    }
                    return "\"" + e.getKey() + "\":" + valueStr;
                })
                .collect(Collectors.joining(",")) + "}";
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
