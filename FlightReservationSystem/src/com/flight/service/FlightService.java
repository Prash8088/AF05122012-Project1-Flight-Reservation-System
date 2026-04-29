package com.flight.service;

import com.flight.dao.FlightDAO;
import com.flight.model.Flight;
import com.flight.util.ConsoleHelper;

import java.util.List;
import java.util.Scanner;

/**
 * FlightService - Handles Flight Module logic:
 *   view all, search, add, update, delete flights.
 */
public class FlightService {

    private final FlightDAO flightDAO = new FlightDAO();
    private final Scanner   sc;

    public FlightService(Scanner sc) {
        this.sc = sc;
    }

    // ── View All Flights ──────────────────────────────────────────────────────

    public void viewAllFlights() {
        ConsoleHelper.printSectionHeader("AVAILABLE FLIGHTS");
        List<Flight> flights = flightDAO.getAllFlights();

        if (flights.isEmpty()) {
            ConsoleHelper.printWarning("No flights available at the moment.");
            return;
        }
        printFlightTable(flights);
    }

    // ── Search Flights ────────────────────────────────────────────────────────

    public List<Flight> searchFlights() {
        ConsoleHelper.printSectionHeader("SEARCH FLIGHTS");

        System.out.print("  From (Source)      : ");
        String source = sc.nextLine().trim();

        System.out.print("  To   (Destination) : ");
        String destination = sc.nextLine().trim();

        System.out.print("  Date (yyyy-MM-dd, or press Enter to skip) : ");
        String date = sc.nextLine().trim();

        List<Flight> results = flightDAO.searchFlights(source, destination, date.isEmpty() ? null : date);

        if (results.isEmpty()) {
            ConsoleHelper.printWarning("No flights found for the given criteria.");
        } else {
            ConsoleHelper.printSuccess(results.size() + " flight(s) found:");
            printFlightTable(results);
        }
        return results;
    }

    // ── Add Flight (Admin) ────────────────────────────────────────────────────

    public void addFlight() {
        ConsoleHelper.printSectionHeader("ADD NEW FLIGHT");

        System.out.print("  Flight Number  : ");
        String flightNumber = sc.nextLine().trim().toUpperCase();

        System.out.print("  Airline Name   : ");
        String airline = sc.nextLine().trim();

        System.out.print("  Source City    : ");
        String source = sc.nextLine().trim();

        System.out.print("  Destination    : ");
        String destination = sc.nextLine().trim();

        System.out.print("  Departure (yyyy-MM-dd HH:mm) : ");
        String departure = sc.nextLine().trim() + ":00";

        System.out.print("  Arrival   (yyyy-MM-dd HH:mm) : ");
        String arrival = sc.nextLine().trim() + ":00";

        int seats = readInt("  Total Seats    : ");
        double price = readDouble("  Ticket Price (₹): ");

        System.out.print("  Class (Economy/Business/First) : ");
        String flightClass = sc.nextLine().trim();
        if (!flightClass.matches("Economy|Business|First")) flightClass = "Economy";

        Flight flight = new Flight(flightNumber, airline, source, destination,
                                   departure, arrival, seats, seats, price, flightClass);

        if (flightDAO.addFlight(flight)) {
            ConsoleHelper.printSuccess("Flight " + flightNumber + " added successfully.");
        } else {
            ConsoleHelper.printError("Failed to add flight. Flight number may already exist.");
        }
    }

    // ── Update Flight (Admin) ─────────────────────────────────────────────────

    public void updateFlight() {
        ConsoleHelper.printSectionHeader("UPDATE FLIGHT");
        viewAllFlights();

        int flightId = readInt("  Enter Flight ID to update : ");
        Flight flight = flightDAO.getFlightById(flightId);

        if (flight == null) {
            ConsoleHelper.printError("Flight not found.");
            return;
        }

        System.out.println("  Leave blank to keep current value.");

        System.out.print("  Airline [" + flight.getAirline() + "] : ");
        String input = sc.nextLine().trim();
        if (!input.isEmpty()) flight.setAirline(input);

        System.out.print("  Price   [₹" + flight.getPrice() + "] : ");
        input = sc.nextLine().trim();
        if (!input.isEmpty()) {
            try { flight.setPrice(Double.parseDouble(input)); }
            catch (NumberFormatException ignored) {}
        }

        System.out.print("  Status  [" + flight.getStatus() + "] (Scheduled/Delayed/Cancelled) : ");
        input = sc.nextLine().trim();
        if (!input.isEmpty() && input.matches("Scheduled|Delayed|Cancelled")) {
            flight.setStatus(input);
        }

        if (flightDAO.updateFlight(flight)) {
            ConsoleHelper.printSuccess("Flight ID " + flightId + " updated successfully.");
        } else {
            ConsoleHelper.printError("Update failed.");
        }
    }

    // ── Delete Flight (Admin) ─────────────────────────────────────────────────

    public void deleteFlight() {
        ConsoleHelper.printSectionHeader("DELETE / CANCEL FLIGHT");
        viewAllFlights();

        int flightId = readInt("  Enter Flight ID to cancel : ");

        System.out.print("  Confirm cancellation? (yes/no) : ");
        String confirm = sc.nextLine().trim();

        if (confirm.equalsIgnoreCase("yes")) {
            if (flightDAO.deleteFlight(flightId)) {
                ConsoleHelper.printSuccess("Flight ID " + flightId + " has been cancelled.");
            } else {
                ConsoleHelper.printError("Flight not found or already cancelled.");
            }
        } else {
            ConsoleHelper.printInfo("Deletion cancelled.");
        }
    }

    // ── Get Flight by ID ──────────────────────────────────────────────────────

    public Flight getFlightById(int id) {
        return flightDAO.getFlightById(id);
    }

    // ── Print Table ───────────────────────────────────────────────────────────

    public void printFlightTable(List<Flight> flights) {
        System.out.println("┌──────────┬──────────────┬──────────────┬──────────────┬──────────────────┬───────┬────────────┐");
        System.out.printf("│ %-8s │ %-12s │ %-12s │ %-12s │ %-16s │ %5s │ %-10s │%n",
                "Flight#", "Airline", "From", "To", "Departure", "Seats", "Price(₹)");
        System.out.println("├──────────┼──────────────┼──────────────┼──────────────┼──────────────────┼───────┼────────────┤");
        for (Flight f : flights) {
            System.out.printf("│ %-8s │ %-12s │ %-12s │ %-12s │ %-16s │ %5d │ ₹%9.2f │%n",
                    f.getFlightNumber(),
                    f.getAirline().length() > 12 ? f.getAirline().substring(0, 12) : f.getAirline(),
                    f.getSource(),
                    f.getDestination(),
                    f.getDepartureTime().length() > 16 ? f.getDepartureTime().substring(0, 16) : f.getDepartureTime(),
                    f.getSeatsAvailable(),
                    f.getPrice());
            System.out.printf("│ %-8s │ %-12s │ %-12s │ %-12s │ %-16s │ %5s │ %-10s │%n",
                    "ID:" + f.getFlightId(), f.getFlightClass(), "", "", "", "", f.getStatus());
            System.out.println("├──────────┼──────────────┼──────────────┼──────────────┼──────────────────┼───────┼────────────┤");
        }
        System.out.println("└──────────┴──────────────┴──────────────┴──────────────┴──────────────────┴───────┴────────────┘");
    }

    // ── Input Helpers ─────────────────────────────────────────────────────────

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                ConsoleHelper.printError("Please enter a valid number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                ConsoleHelper.printError("Please enter a valid amount.");
            }
        }
    }
}
