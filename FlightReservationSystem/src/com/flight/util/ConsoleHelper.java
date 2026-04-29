package com.flight.util;

/**
 * ConsoleHelper - Utility class for formatted console output.
 */
public class ConsoleHelper {

    public static final String RESET  = "\u001B[0m";
    public static final String GREEN  = "\u001B[32m";
    public static final String RED    = "\u001B[31m";
    public static final String YELLOW = "\u001B[33m";
    public static final String CYAN   = "\u001B[36m";
    public static final String BOLD   = "\u001B[1m";

    public static void printLine() {
        System.out.println("─".repeat(70));
    }

    public static void printDoubleLine() {
        System.out.println("═".repeat(70));
    }

    public static void printSuccess(String msg) {
        System.out.println(GREEN + "✔ " + msg + RESET);
    }

    public static void printError(String msg) {
        System.out.println(RED + "✘ " + msg + RESET);
    }

    public static void printInfo(String msg) {
        System.out.println(CYAN + "ℹ " + msg + RESET);
    }

    public static void printWarning(String msg) {
        System.out.println(YELLOW + "⚠ " + msg + RESET);
    }

    public static void printHeader(String title) {
        printDoubleLine();
        int pad = (70 - title.length()) / 2;
        System.out.println(" ".repeat(pad) + BOLD + title + RESET);
        printDoubleLine();
    }

    public static void printSectionHeader(String title) {
        System.out.println("\n" + CYAN + BOLD + "── " + title + " " + "─".repeat(Math.max(0, 65 - title.length())) + RESET);
    }

    /**
     * Generates a unique booking ID: BK + timestamp suffix.
     */
    public static String generateBookingId() {
        long ts = System.currentTimeMillis();
        return "BK" + String.valueOf(ts).substring(7);
    }

    /**
     * Generates a seat number based on seat index and class.
     */
    public static String generateSeatNumber(String flightClass, int index) {
        char row = (char) ('A' + (index / 6));
        int col = (index % 6) + 1;
        String prefix = flightClass.equals("Business") ? "B" : flightClass.equals("First") ? "F" : "E";
        return prefix + row + col;
    }
}
