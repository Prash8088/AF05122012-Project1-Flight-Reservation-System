package com.flight.service;

import com.flight.dao.UserDAO;
import com.flight.model.User;
import com.flight.util.ConsoleHelper;

import java.util.Scanner;

/**
 * UserService - Handles User Module logic:
 *   register, login, view profile.
 */
public class UserService {

    private final UserDAO    userDAO = new UserDAO();
    private final Scanner    sc;

    public UserService(Scanner sc) {
        this.sc = sc;
    }

    // ── Register ──────────────────────────────────────────────────────────────

    public User register() {
        ConsoleHelper.printSectionHeader("NEW USER REGISTRATION");

        System.out.print("  Full Name    : ");
        String name = sc.nextLine().trim();

        System.out.print("  Email        : ");
        String email = sc.nextLine().trim();

        if (userDAO.emailExists(email)) {
            ConsoleHelper.printError("Email is already registered. Please log in.");
            return null;
        }

        System.out.print("  Password     : ");
        String password = sc.nextLine().trim();

        System.out.print("  Phone Number : ");
        String phone = sc.nextLine().trim();

        // Basic validations
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            ConsoleHelper.printError("Name, email and password cannot be empty.");
            return null;
        }
        if (!email.contains("@") || !email.contains(".")) {
            ConsoleHelper.printError("Invalid email format.");
            return null;
        }
        if (password.length() < 6) {
            ConsoleHelper.printError("Password must be at least 6 characters.");
            return null;
        }

        User user = new User(name, email, password, phone);
        if (userDAO.registerUser(user)) {
            ConsoleHelper.printSuccess("Registration successful! You can now log in.");
            return userDAO.loginUser(email, password);
        } else {
            ConsoleHelper.printError("Registration failed. Please try again.");
            return null;
        }
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    public User login() {
        ConsoleHelper.printSectionHeader("USER LOGIN");

        System.out.print("  Email    : ");
        String email = sc.nextLine().trim();

        System.out.print("  Password : ");
        String password = sc.nextLine().trim();

        User user = userDAO.loginUser(email, password);
        if (user != null) {
            ConsoleHelper.printSuccess("Login successful! Welcome, " + user.getName() + ".");
        } else {
            ConsoleHelper.printError("Invalid email or password.");
        }
        return user;
    }

    // ── Admin Login ───────────────────────────────────────────────────────────

    public User adminLogin() {
        ConsoleHelper.printSectionHeader("ADMIN LOGIN");

        System.out.print("  Admin Email    : ");
        String email = sc.nextLine().trim();

        System.out.print("  Admin Password : ");
        String password = sc.nextLine().trim();

        // Admin is identified by email; in production use a roles column
        User user = userDAO.loginUser(email, password);
        if (user != null && user.getEmail().equalsIgnoreCase("admin@flightreserve.com")) {
            ConsoleHelper.printSuccess("Admin login successful! Welcome, " + user.getName() + ".");
            return user;
        }
        ConsoleHelper.printError("Invalid admin credentials.");
        return null;
    }

    // ── View Profile ──────────────────────────────────────────────────────────

    public void viewProfile(User user) {
        ConsoleHelper.printSectionHeader("MY PROFILE");
        System.out.printf("  %-15s : %d%n",   "User ID",  user.getUserId());
        System.out.printf("  %-15s : %s%n",   "Name",     user.getName());
        System.out.printf("  %-15s : %s%n",   "Email",    user.getEmail());
        System.out.printf("  %-15s : %s%n",   "Phone",    user.getPhone() != null ? user.getPhone() : "—");
        System.out.println();
    }
}
