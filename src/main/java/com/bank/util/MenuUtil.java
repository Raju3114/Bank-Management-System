package com.bank.util;

/**
 * Utility class to assist with CLI formatting, borders, tables, and colors.
 * Helps create a professional and engaging user interface in the command line.
 */
public class MenuUtil {

    // ANSI Escape Codes for coloring text
    public static final String RESET = "\u001B[0m";
    public static final String BLACK = "\u001B[30m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";

    // Text style modifications
    public static final String BOLD = "\u001B[1m";

    private MenuUtil() {}

    /**
     * Prints a stylized boxed header.
     */
    public static void printHeader(String title) {
        int width = 60;
        String border = "╔" + "═".repeat(width - 2) + "╗";
        String emptyBorder = "║" + " ".repeat(width - 2) + "║";
        
        System.out.println(CYAN + BOLD + border + RESET);
        
        // Center the title
        int padding = (width - 2 - title.length()) / 2;
        String leftPad = " ".repeat(padding);
        String rightPad = " ".repeat(width - 2 - title.length() - padding);
        System.out.println(CYAN + BOLD + "║" + RESET + leftPad + BOLD + YELLOW + title + RESET + rightPad + CYAN + BOLD + "║" + RESET);
        
        System.out.println(CYAN + BOLD + "╚" + "═".repeat(width - 2) + "╝" + RESET);
    }

    /**
     * Prints a simple divider line.
     */
    public static void printDivider() {
        System.out.println(CYAN + "═".repeat(60) + RESET);
    }

    /**
     * Prints a success message in green.
     */
    public static void printSuccess(String message) {
        System.out.println(GREEN + BOLD + "✔ SUCCESS: " + RESET + GREEN + message + RESET);
    }

    /**
     * Prints an error message in red.
     */
    public static void printError(String message) {
        System.out.println(RED + BOLD + "✘ ERROR: " + RESET + RED + message + RESET);
    }

    /**
     * Prints a warning message in yellow.
     */
    public static void printWarning(String message) {
        System.out.println(YELLOW + BOLD + "⚠ WARNING: " + RESET + YELLOW + message + RESET);
    }

    /**
     * Formats a menu item entry.
     */
    public static void printMenuOption(String num, String text) {
        System.out.printf("  [%s%s%s] %s\n", CYAN + BOLD, num, RESET, text);
    }
}
