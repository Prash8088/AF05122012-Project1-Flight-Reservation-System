package com.flight.dao;

import com.flight.model.Flight;
import com.flight.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * FlightDAO - Handles all JDBC operations related to the Flights table.
 */
public class FlightDAO {

    // ── Add Flight ────────────────────────────────────────────────────────────

    public boolean addFlight(Flight flight) {
        String sql = "INSERT INTO flights (flight_number, airline, source, destination, " +
                     "departure_time, arrival_time, total_seats, seats_available, price, flight_class) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1,  flight.getFlightNumber());
            ps.setString(2,  flight.getAirline());
            ps.setString(3,  flight.getSource());
            ps.setString(4,  flight.getDestination());
            ps.setString(5,  flight.getDepartureTime());
            ps.setString(6,  flight.getArrivalTime());
            ps.setInt(7,     flight.getTotalSeats());
            ps.setInt(8,     flight.getSeatsAvailable());
            ps.setDouble(9,  flight.getPrice());
            ps.setString(10, flight.getFlightClass());

            return ps.executeUpdate() > 0;

        } catch (SQLIntegrityConstraintViolationException e) {
            System.err.println("[FlightDAO] Flight number already exists: " + flight.getFlightNumber());
            return false;
        } catch (SQLException e) {
            System.err.println("[FlightDAO] addFlight error: " + e.getMessage());
            return false;
        }
    }

    // ── Get All Flights ───────────────────────────────────────────────────────

    public List<Flight> getAllFlights() {
        List<Flight> flights = new ArrayList<>();
        String sql = "SELECT * FROM flights WHERE status != 'Cancelled' ORDER BY departure_time";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) flights.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("[FlightDAO] getAllFlights error: " + e.getMessage());
        }
        return flights;
    }

    // ── Search Flights ────────────────────────────────────────────────────────

    /**
     * Searches flights by source, destination and optional date (yyyy-MM-dd).
     */
    public List<Flight> searchFlights(String source, String destination, String date) {
        List<Flight> flights = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT * FROM flights WHERE LOWER(source) = LOWER(?) AND LOWER(destination) = LOWER(?) " +
            "AND seats_available > 0 AND status = 'Scheduled'");

        if (date != null && !date.isEmpty()) {
            sql.append(" AND DATE(departure_time) = ?");
        }
        sql.append(" ORDER BY departure_time");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            ps.setString(1, source);
            ps.setString(2, destination);
            if (date != null && !date.isEmpty()) {
                ps.setString(3, date);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) flights.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("[FlightDAO] searchFlights error: " + e.getMessage());
        }
        return flights;
    }

    // ── Get By ID ─────────────────────────────────────────────────────────────

    public Flight getFlightById(int flightId) {
        String sql = "SELECT * FROM flights WHERE flight_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, flightId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);

        } catch (SQLException e) {
            System.err.println("[FlightDAO] getFlightById error: " + e.getMessage());
        }
        return null;
    }

    // ── Update Flight ─────────────────────────────────────────────────────────

    public boolean updateFlight(Flight flight) {
        String sql = "UPDATE flights SET airline=?, source=?, destination=?, departure_time=?, " +
                     "arrival_time=?, total_seats=?, seats_available=?, price=?, " +
                     "flight_class=?, status=? WHERE flight_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1,  flight.getAirline());
            ps.setString(2,  flight.getSource());
            ps.setString(3,  flight.getDestination());
            ps.setString(4,  flight.getDepartureTime());
            ps.setString(5,  flight.getArrivalTime());
            ps.setInt(6,     flight.getTotalSeats());
            ps.setInt(7,     flight.getSeatsAvailable());
            ps.setDouble(8,  flight.getPrice());
            ps.setString(9,  flight.getFlightClass());
            ps.setString(10, flight.getStatus());
            ps.setInt(11,    flight.getFlightId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[FlightDAO] updateFlight error: " + e.getMessage());
            return false;
        }
    }

    // ── Delete Flight ─────────────────────────────────────────────────────────

    public boolean deleteFlight(int flightId) {
        String sql = "UPDATE flights SET status = 'Cancelled' WHERE flight_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, flightId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[FlightDAO] deleteFlight error: " + e.getMessage());
            return false;
        }
    }

    // ── Update Seat Availability ──────────────────────────────────────────────

    public boolean decrementSeat(int flightId) {
        String sql = "UPDATE flights SET seats_available = seats_available - 1 " +
                     "WHERE flight_id = ? AND seats_available > 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, flightId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[FlightDAO] decrementSeat error: " + e.getMessage());
            return false;
        }
    }

    public boolean incrementSeat(int flightId) {
        String sql = "UPDATE flights SET seats_available = seats_available + 1 WHERE flight_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, flightId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[FlightDAO] incrementSeat error: " + e.getMessage());
            return false;
        }
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private Flight mapRow(ResultSet rs) throws SQLException {
        Flight f = new Flight();
        f.setFlightId(rs.getInt("flight_id"));
        f.setFlightNumber(rs.getString("flight_number"));
        f.setAirline(rs.getString("airline"));
        f.setSource(rs.getString("source"));
        f.setDestination(rs.getString("destination"));
        f.setDepartureTime(rs.getString("departure_time"));
        f.setArrivalTime(rs.getString("arrival_time"));
        f.setTotalSeats(rs.getInt("total_seats"));
        f.setSeatsAvailable(rs.getInt("seats_available"));
        f.setPrice(rs.getDouble("price"));
        f.setFlightClass(rs.getString("flight_class"));
        f.setStatus(rs.getString("status"));
        return f;
    }
}
