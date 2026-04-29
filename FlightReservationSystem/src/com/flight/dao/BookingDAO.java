package com.flight.dao;

import com.flight.model.Booking;
import com.flight.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * BookingDAO - Handles all JDBC operations related to the Bookings table.
 */
public class BookingDAO {

    // ── Create Booking ────────────────────────────────────────────────────────

    public boolean createBooking(Booking booking) {
        String sql = "INSERT INTO bookings (booking_id, user_id, flight_id, passenger_name, " +
                     "seat_no, flight_class, status, amount_paid) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, booking.getBookingId());
            ps.setInt(2,    booking.getUserId());
            ps.setInt(3,    booking.getFlightId());
            ps.setString(4, booking.getPassengerName());
            ps.setString(5, booking.getSeatNo());
            ps.setString(6, booking.getFlightClass());
            ps.setString(7, "Confirmed");
            ps.setDouble(8, booking.getAmountPaid());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[BookingDAO] createBooking error: " + e.getMessage());
            return false;
        }
    }

    // ── Get Bookings by User ──────────────────────────────────────────────────

    public List<Booking> getBookingsByUserId(int userId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, f.flight_number, f.source, f.destination, f.departure_time " +
                     "FROM bookings b JOIN flights f ON b.flight_id = f.flight_id " +
                     "WHERE b.user_id = ? ORDER BY b.booking_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs, true));

        } catch (SQLException e) {
            System.err.println("[BookingDAO] getBookingsByUserId error: " + e.getMessage());
        }
        return list;
    }

    // ── Get Booking by ID ─────────────────────────────────────────────────────

    public Booking getBookingById(String bookingId) {
        String sql = "SELECT b.*, f.flight_number, f.source, f.destination, f.departure_time " +
                     "FROM bookings b JOIN flights f ON b.flight_id = f.flight_id " +
                     "WHERE b.booking_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, bookingId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs, true);

        } catch (SQLException e) {
            System.err.println("[BookingDAO] getBookingById error: " + e.getMessage());
        }
        return null;
    }

    // ── Cancel Booking ────────────────────────────────────────────────────────

    public boolean cancelBooking(String bookingId) {
        String sql = "UPDATE bookings SET status = 'Cancelled' WHERE booking_id = ? AND status = 'Confirmed'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, bookingId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[BookingDAO] cancelBooking error: " + e.getMessage());
            return false;
        }
    }

    // ── Get All Bookings (Admin) ───────────────────────────────────────────────

    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, f.flight_number, f.source, f.destination, f.departure_time " +
                     "FROM bookings b JOIN flights f ON b.flight_id = f.flight_id " +
                     "ORDER BY b.booking_date DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) list.add(mapRow(rs, true));

        } catch (SQLException e) {
            System.err.println("[BookingDAO] getAllBookings error: " + e.getMessage());
        }
        return list;
    }

    // ── Booking Exists for User ───────────────────────────────────────────────

    public boolean hasActiveBooking(int userId, int flightId) {
        String sql = "SELECT 1 FROM bookings WHERE user_id=? AND flight_id=? AND status='Confirmed'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, flightId);
            return ps.executeQuery().next();

        } catch (SQLException e) {
            System.err.println("[BookingDAO] hasActiveBooking error: " + e.getMessage());
        }
        return false;
    }

    // ── Revenue Report ────────────────────────────────────────────────────────

    public double getTotalRevenue() {
        String sql = "SELECT COALESCE(SUM(amount_paid), 0) FROM bookings WHERE status='Confirmed'";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) return rs.getDouble(1);

        } catch (SQLException e) {
            System.err.println("[BookingDAO] getTotalRevenue error: " + e.getMessage());
        }
        return 0.0;
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private Booking mapRow(ResultSet rs, boolean joinedFlight) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getString("booking_id"));
        b.setUserId(rs.getInt("user_id"));
        b.setFlightId(rs.getInt("flight_id"));
        b.setPassengerName(rs.getString("passenger_name"));
        b.setSeatNo(rs.getString("seat_no"));
        b.setFlightClass(rs.getString("flight_class"));
        b.setBookingDate(rs.getString("booking_date"));
        b.setStatus(rs.getString("status"));
        b.setAmountPaid(rs.getDouble("amount_paid"));
        if (joinedFlight) {
            b.setFlightNumber(rs.getString("flight_number"));
            b.setSource(rs.getString("source"));
            b.setDestination(rs.getString("destination"));
            b.setDepartureTime(rs.getString("departure_time"));
        }
        return b;
    }
}
