package com.flight.service;

import com.flight.dao.BookingDAO;
import com.flight.dao.FlightDAO;
import com.flight.model.Booking;
import com.flight.model.Flight;
import com.flight.model.User;
import com.flight.util.ConsoleHelper;

import java.util.List;
import java.util.Scanner;

/**
 * BookingService - Handles Booking and Cancellation Module logic.
 */
public class BookingService {

    private final BookingDAO  bookingDAO  = new BookingDAO();
    private final FlightDAO   flightDAO   = new FlightDAO();
    private final FlightService flightSvc;
    private final Scanner     sc;

    public BookingService(Scanner sc) {
        this.sc         = sc;
        this.flightSvc  = new FlightService(sc);
    }

    // ── Book Ticket ───────────────────────────────────────────────────────────

    public void bookTicket(User user) {
        ConsoleHelper.printSectionHeader("BOOK A FLIGHT");

        // Step 1 — search or view flights
        System.out.println("  1. Search for a specific flight");
        System.out.println("  2. View all available flights");
        System.out.print("  Your choice : ");
        String choice = sc.nextLine().trim();

        List<Flight> flights;
        if (choice.equals("1")) {
            flights = flightSvc.searchFlights();
        } else {
            flightSvc.viewAllFlights();
            flights = null; // user will pick by ID
        }

        if (flights != null && flights.isEmpty()) return;

        // Step 2 — pick flight
        int flightId = readInt("  Enter Flight ID to book : ");
        Flight flight = flightDAO.getFlightById(flightId);

        if (flight == null) {
            ConsoleHelper.printError("Flight not found.");
            return;
        }
        if (flight.getSeatsAvailable() <= 0) {
            ConsoleHelper.printError("No seats available on this flight.");
            return;
        }
        if (!flight.getStatus().equals("Scheduled")) {
            ConsoleHelper.printError("This flight is " + flight.getStatus() + " and cannot be booked.");
            return;
        }
        if (bookingDAO.hasActiveBooking(user.getUserId(), flightId)) {
            ConsoleHelper.printWarning("You already have an active booking for this flight.");
            return;
        }

        // Step 3 — passenger name
        System.out.print("  Passenger Name (as on ID) : ");
        String passengerName = sc.nextLine().trim();
        if (passengerName.isEmpty()) passengerName = user.getName();

        // Step 4 — confirm and pay
        int bookedCount = flight.getTotalSeats() - flight.getSeatsAvailable();
        String seatNo   = ConsoleHelper.generateSeatNumber(flight.getFlightClass(), bookedCount);

        ConsoleHelper.printLine();
        System.out.printf("  Flight   : %s (%s)%n",     flight.getFlightNumber(), flight.getAirline());
        System.out.printf("  Route    : %s → %s%n",     flight.getSource(), flight.getDestination());
        System.out.printf("  Departs  : %s%n",          flight.getDepartureTime());
        System.out.printf("  Seat     : %s  |  Class : %s%n", seatNo, flight.getFlightClass());
        System.out.printf("  Amount   : ₹%.2f%n",       flight.getPrice());
        ConsoleHelper.printLine();

        System.out.print("  Confirm booking? (yes/no) : ");
        if (!sc.nextLine().trim().equalsIgnoreCase("yes")) {
            ConsoleHelper.printInfo("Booking cancelled.");
            return;
        }

        // Step 5 — persist
        String bookingId = ConsoleHelper.generateBookingId();
        Booking booking  = new Booking(bookingId, user.getUserId(), flightId,
                                        passengerName, seatNo,
                                        flight.getFlightClass(), flight.getPrice());

        boolean saved  = bookingDAO.createBooking(booking);
        boolean seated = flightDAO.decrementSeat(flightId);

        if (saved && seated) {
            // Re-fetch for full receipt display
            Booking full = bookingDAO.getBookingById(bookingId);
            ConsoleHelper.printSuccess("Booking confirmed!");
            if (full != null) full.printReceipt();
            else booking.printReceipt();
        } else {
            ConsoleHelper.printError("Booking failed. Please try again.");
        }
    }

    // ── View My Bookings ──────────────────────────────────────────────────────

    public void viewMyBookings(User user) {
        ConsoleHelper.printSectionHeader("MY BOOKINGS");
        List<Booking> bookings = bookingDAO.getBookingsByUserId(user.getUserId());

        if (bookings.isEmpty()) {
            ConsoleHelper.printWarning("You have no bookings yet.");
            return;
        }

        System.out.printf("%-14s │ %-14s │ %-22s │ %-8s │ %-11s │ %s%n",
                "Booking ID", "Flight", "Route", "Seat", "Amount(₹)", "Status");
        ConsoleHelper.printLine();

        for (Booking b : bookings) {
            System.out.printf("%-14s │ %-14s │ %-10s→%-10s │ %-8s │ ₹%9.2f │ %s%n",
                    b.getBookingId(),
                    b.getFlightNumber() != null ? b.getFlightNumber() : "—",
                    b.getSource()       != null ? b.getSource()       : "—",
                    b.getDestination()  != null ? b.getDestination()  : "—",
                    b.getSeatNo(),
                    b.getAmountPaid(),
                    b.getStatus());
        }
        System.out.println();
    }

    // ── View Booking Details ──────────────────────────────────────────────────

    public void viewBookingDetails(User user) {
        ConsoleHelper.printSectionHeader("BOOKING DETAILS");

        System.out.print("  Enter Booking ID : ");
        String bookingId = sc.nextLine().trim();

        Booking booking = bookingDAO.getBookingById(bookingId);
        if (booking == null) {
            ConsoleHelper.printError("Booking not found.");
            return;
        }
        if (booking.getUserId() != user.getUserId()) {
            ConsoleHelper.printError("Access denied. This booking does not belong to your account.");
            return;
        }
        booking.printReceipt();
    }

    // ── Cancel Booking ────────────────────────────────────────────────────────

    public void cancelBooking(User user) {
        ConsoleHelper.printSectionHeader("CANCEL BOOKING");
        viewMyBookings(user);

        System.out.print("  Enter Booking ID to cancel : ");
        String bookingId = sc.nextLine().trim();

        Booking booking = bookingDAO.getBookingById(bookingId);
        if (booking == null) {
            ConsoleHelper.printError("Booking not found.");
            return;
        }
        if (booking.getUserId() != user.getUserId()) {
            ConsoleHelper.printError("Access denied.");
            return;
        }
        if (!booking.getStatus().equals("Confirmed")) {
            ConsoleHelper.printWarning("This booking is already " + booking.getStatus() + ".");
            return;
        }

        // Refund calculation (75% refund simulation)
        double refund = booking.getAmountPaid() * 0.75;
        System.out.printf("  Cancellation Refund : ₹%.2f (75%% of ₹%.2f)%n",
                refund, booking.getAmountPaid());

        System.out.print("  Proceed with cancellation? (yes/no) : ");
        if (!sc.nextLine().trim().equalsIgnoreCase("yes")) {
            ConsoleHelper.printInfo("Cancellation aborted.");
            return;
        }

        boolean cancelled = bookingDAO.cancelBooking(bookingId);
        boolean seatBack  = flightDAO.incrementSeat(booking.getFlightId());

        if (cancelled && seatBack) {
            ConsoleHelper.printSuccess("Booking " + bookingId + " cancelled. Refund of ₹" +
                    String.format("%.2f", refund) + " will be processed in 5-7 business days.");
        } else {
            ConsoleHelper.printError("Cancellation failed. Please try again.");
        }
    }

    // ── Admin: View All Bookings ───────────────────────────────────────────────

    public void viewAllBookings() {
        ConsoleHelper.printSectionHeader("ALL BOOKINGS");
        List<Booking> bookings = bookingDAO.getAllBookings();

        if (bookings.isEmpty()) {
            ConsoleHelper.printWarning("No bookings found.");
            return;
        }

        System.out.printf("%-14s │ %5s │ %-14s │ %-20s │ %-8s │ %-11s │ %s%n",
                "Booking ID", "User", "Flight", "Passenger", "Seat", "Amount(₹)", "Status");
        ConsoleHelper.printLine();

        for (Booking b : bookings) {
            System.out.printf("%-14s │ %5d │ %-14s │ %-20s │ %-8s │ ₹%9.2f │ %s%n",
                    b.getBookingId(),
                    b.getUserId(),
                    b.getFlightNumber() != null ? b.getFlightNumber() : "—",
                    b.getPassengerName(),
                    b.getSeatNo(),
                    b.getAmountPaid(),
                    b.getStatus());
        }

        double revenue = bookingDAO.getTotalRevenue();
        System.out.println();
        ConsoleHelper.printInfo(String.format("Total Revenue (Confirmed bookings): ₹%.2f", revenue));
        System.out.println();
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
}
