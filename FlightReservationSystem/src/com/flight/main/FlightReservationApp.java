package com.flight.main;

import com.flight.model.User;
import com.flight.service.BookingService;
import com.flight.service.FlightService;
import com.flight.service.UserService;
import com.flight.util.ConsoleHelper;
import com.flight.util.DBConnection;

import java.util.Scanner;

/**
 * FlightReservationApp - Main entry point.
 *
 * Menu hierarchy:
 *   Landing  → Register / User Login / Admin Login / Exit
 *   User     → View Flights / Search / Book / My Bookings / View Booking / Cancel / Profile / Logout
 *   Admin    → View Flights / Add / Update / Delete / View All Bookings / Logout
 */
public class FlightReservationApp {

    private static final Scanner      sc             = new Scanner(System.in);
    private static final UserService  userService    = new UserService(sc);
    private static final FlightService flightService = new FlightService(sc);
    private static final BookingService bookingService = new BookingService(sc);

    public static void main(String[] args) {

        printBanner();

        // Verify DB connection at startup
        try {
            DBConnection.getConnection();
        } catch (Exception e) {
            ConsoleHelper.printError("Cannot connect to database: " + e.getMessage());
            ConsoleHelper.printInfo("Please verify your DB credentials in DBConnection.java and that MySQL is running.");
            return;
        }

        boolean running = true;
        while (running) {
            printLandingMenu();
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> handleUserRegistration();
                case "2" -> handleUserSession();
                case "3" -> handleAdminSession();
                case "4" -> {
                    running = false;
                    ConsoleHelper.printInfo("Thank you for using Flight Reservation System. Goodbye!");
                    DBConnection.closeConnection();
                }
                default  -> ConsoleHelper.printError("Invalid choice. Please select 1-4.");
            }
        }
        sc.close();
    }

    // ── Landing Menu ──────────────────────────────────────────────────────────

    private static void printLandingMenu() {
        System.out.println();
        ConsoleHelper.printLine();
        System.out.println("  1. Register");
        System.out.println("  2. User Login");
        System.out.println("  3. Admin Login");
        System.out.println("  4. Exit");
        ConsoleHelper.printLine();
        System.out.print("  Enter choice : ");
    }

    // ── Registration ──────────────────────────────────────────────────────────

    private static void handleUserRegistration() {
        User user = userService.register();
        if (user != null) {
            runUserMenu(user); // Auto-login after register
        }
    }

    // ── User Session ──────────────────────────────────────────────────────────

    private static void handleUserSession() {
        User user = userService.login();
        if (user != null && !user.getEmail().equalsIgnoreCase("admin@flightreserve.com")) {
            runUserMenu(user);
        } else if (user != null) {
            ConsoleHelper.printError("Please use Admin Login for admin accounts.");
        }
    }

    private static void runUserMenu(User user) {
        boolean loggedIn = true;
        while (loggedIn) {
            printUserMenu(user);
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> flightService.viewAllFlights();
                case "2" -> flightService.searchFlights();
                case "3" -> bookingService.bookTicket(user);
                case "4" -> bookingService.viewMyBookings(user);
                case "5" -> bookingService.viewBookingDetails(user);
                case "6" -> bookingService.cancelBooking(user);
                case "7" -> userService.viewProfile(user);
                case "8" -> {
                    loggedIn = false;
                    ConsoleHelper.printInfo("Logged out. See you again, " + user.getName() + "!");
                }
                default  -> ConsoleHelper.printError("Invalid choice. Please select 1-8.");
            }
        }
    }

    private static void printUserMenu(User user) {
        System.out.println();
        ConsoleHelper.printLine();
        System.out.println(ConsoleHelper.CYAN + ConsoleHelper.BOLD +
                "  USER MENU  —  Welcome, " + user.getName() + ConsoleHelper.RESET);
        ConsoleHelper.printLine();
        System.out.println("  1. View All Available Flights");
        System.out.println("  2. Search Flights");
        System.out.println("  3. Book a Ticket");
        System.out.println("  4. View My Bookings");
        System.out.println("  5. View Booking Details");
        System.out.println("  6. Cancel Booking");
        System.out.println("  7. My Profile");
        System.out.println("  8. Logout");
        ConsoleHelper.printLine();
        System.out.print("  Enter choice : ");
    }

    // ── Admin Session ─────────────────────────────────────────────────────────

    private static void handleAdminSession() {
        User admin = userService.adminLogin();
        if (admin != null) {
            runAdminMenu(admin);
        }
    }

    private static void runAdminMenu(User admin) {
        boolean loggedIn = true;
        while (loggedIn) {
            printAdminMenu();
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> flightService.viewAllFlights();
                case "2" -> flightService.addFlight();
                case "3" -> flightService.updateFlight();
                case "4" -> flightService.deleteFlight();
                case "5" -> bookingService.viewAllBookings();
                case "6" -> {
                    loggedIn = false;
                    ConsoleHelper.printInfo("Admin logged out.");
                }
                default  -> ConsoleHelper.printError("Invalid choice. Please select 1-6.");
            }
        }
    }

    private static void printAdminMenu() {
        System.out.println();
        ConsoleHelper.printLine();
        System.out.println(ConsoleHelper.YELLOW + ConsoleHelper.BOLD +
                "  ADMIN PANEL" + ConsoleHelper.RESET);
        ConsoleHelper.printLine();
        System.out.println("  1. View All Flights");
        System.out.println("  2. Add New Flight");
        System.out.println("  3. Update Flight Details");
        System.out.println("  4. Cancel / Delete Flight");
        System.out.println("  5. View All Bookings & Revenue");
        System.out.println("  6. Logout");
        ConsoleHelper.printLine();
        System.out.print("  Enter choice : ");
    }

    // ── Banner ────────────────────────────────────────────────────────────────

    private static void printBanner() {
        System.out.println();
        ConsoleHelper.printDoubleLine();
        System.out.println(ConsoleHelper.CYAN + ConsoleHelper.BOLD);
        System.out.println("     ✈   FLIGHT RESERVATION SYSTEM  ✈");
        System.out.println("         Powered by Java & JDBC/MySQL");
        System.out.print(ConsoleHelper.RESET);
        ConsoleHelper.printDoubleLine();
    }
}
