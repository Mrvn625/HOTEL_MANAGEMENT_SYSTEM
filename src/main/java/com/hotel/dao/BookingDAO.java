package com.hotel.dao;

import com.hotel.model.Booking;
import com.hotel.util.DBConnection;

import javax.swing.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    public static List<Booking> getPendingPayments() {
        List<Booking> bookings = new ArrayList<>();
        String query = "SELECT * FROM bookings WHERE booking_status <> 'Paid'";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Booking b = new Booking(
                        rs.getInt("booking_id"),
                        rs.getInt("guest_id"),
                        rs.getInt("room_id"),
                        rs.getInt("num_of_guests"),
                        rs.getDate("check_in_date").toLocalDate(),
                        rs.getDate("check_out_date").toLocalDate(),
                        rs.getDouble("total_bill"),
                        rs.getString("booking_status")
                );
                bookings.add(b);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    public static int createBooking(Booking booking) {
        if (!booking.getCheckOutDate().isAfter(booking.getCheckInDate())) {
            JOptionPane.showMessageDialog(null,
                    "Check-out date must be after check-in date!");
            return 0;
        }

        String query = "INSERT INTO bookings (guest_id, room_id, num_of_guests, check_in_date, check_out_date, total_bill, booking_status, reservation_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, booking.getGuestId());
            ps.setInt(2, booking.getRoomId());
            ps.setInt(3, booking.getNumOfGuests());
            ps.setDate(4, Date.valueOf(booking.getCheckInDate()));
            ps.setDate(5, Date.valueOf(booking.getCheckOutDate()));
            ps.setDouble(6, booking.getTotalBill());
            ps.setString(7, booking.getStatus());

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) return 0;

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public static boolean updateBookingStatus(int bookingId, String status) {
        String query = "UPDATE bookings SET booking_status = ? WHERE booking_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, status);
            ps.setInt(2, bookingId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ✅ NEW: full updateBooking() for editing
    public static boolean updateBooking(Booking booking) {
        String sql = "UPDATE bookings SET guest_id = ?, room_id = ?, num_of_guests = ?, " +
                "check_in_date = ?, check_out_date = ?, total_bill = ?, booking_status = ? " +
                "WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, booking.getGuestId());
            stmt.setInt(2, booking.getRoomId());
            stmt.setInt(3, booking.getNumOfGuests());
            stmt.setDate(4, java.sql.Date.valueOf(booking.getCheckInDate()));
            stmt.setDate(5, java.sql.Date.valueOf(booking.getCheckOutDate()));
            stmt.setDouble(6, booking.getTotalBill());
            stmt.setString(7, booking.getStatus());
            stmt.setInt(8, booking.getBookingId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<Booking> getBookingsByStatus(String status) {
        List<Booking> bookings = new ArrayList<>();
        String query = "SELECT * FROM bookings WHERE booking_status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Booking b = new Booking(
                        rs.getInt("booking_id"),
                        rs.getInt("guest_id"),
                        rs.getInt("room_id"),
                        rs.getInt("num_of_guests"),
                        rs.getDate("check_in_date").toLocalDate(),
                        rs.getDate("check_out_date").toLocalDate(),
                        rs.getDouble("total_bill"),
                        rs.getString("booking_status")
                );
                bookings.add(b);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    public static boolean forceDeleteBooking(int bookingId) {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps1 = conn.prepareStatement(
                    "DELETE FROM payments WHERE booking_id = ?")) {
                ps1.setInt(1, bookingId);
                ps1.executeUpdate();
            }

            try (PreparedStatement ps2 = conn.prepareStatement(
                    "DELETE FROM bookings WHERE booking_id = ?")) {
                ps2.setInt(1, bookingId);
                ps2.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        String query = "SELECT * FROM bookings";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Booking b = new Booking(
                        rs.getInt("booking_id"),
                        rs.getInt("guest_id"),
                        rs.getInt("room_id"),
                        rs.getInt("num_of_guests"),
                        rs.getDate("check_in_date").toLocalDate(),
                        rs.getDate("check_out_date").toLocalDate(),
                        rs.getDouble("total_bill"),
                        rs.getString("booking_status")
                );
                bookings.add(b);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    public static Booking getBookingById(int bookingId) {
        Booking booking = null;
        String query = "SELECT * FROM bookings WHERE booking_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, bookingId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    booking = new Booking(
                            rs.getInt("booking_id"),
                            rs.getInt("guest_id"),
                            rs.getInt("room_id"),
                            rs.getInt("num_of_guests"),
                            rs.getDate("check_in_date").toLocalDate(),
                            rs.getDate("check_out_date").toLocalDate(),
                            rs.getDouble("total_bill"),
                            rs.getString("booking_status") // ✅ fixed column name
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return booking;
    }public static boolean createBookingWithPayment(Booking booking, String paymentMethod) {
        String bookingQuery = "INSERT INTO bookings (guest_id, room_id, num_of_guests, check_in_date, check_out_date, total_bill, booking_status, reservation_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
        String paymentQuery = "INSERT INTO payments (booking_id, amount_paid, payment_method, payment_date) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false); // start transaction

            int bookingId;
            try (PreparedStatement psBooking = conn.prepareStatement(bookingQuery, Statement.RETURN_GENERATED_KEYS)) {
                psBooking.setInt(1, booking.getGuestId());
                psBooking.setInt(2, booking.getRoomId());
                psBooking.setInt(3, booking.getNumOfGuests());
                psBooking.setDate(4, Date.valueOf(booking.getCheckInDate()));
                psBooking.setDate(5, Date.valueOf(booking.getCheckOutDate()));
                psBooking.setDouble(6, booking.getTotalBill());
                psBooking.setString(7, booking.getStatus());

                int affected = psBooking.executeUpdate();
                if (affected == 0) {
                    conn.rollback();
                    return false;
                }

                try (ResultSet rs = psBooking.getGeneratedKeys()) {
                    if (rs.next()) bookingId = rs.getInt(1);
                    else {
                        conn.rollback();
                        return false;
                    }
                }
            }

            try (PreparedStatement psPayment = conn.prepareStatement(paymentQuery)) {
                psPayment.setInt(1, bookingId);
                psPayment.setDouble(2, booking.getTotalBill());
                psPayment.setString(3, paymentMethod);
                psPayment.setTimestamp(4, new Timestamp(System.currentTimeMillis()));

                psPayment.executeUpdate();
            }

            // Update booking status to Paid
            try (PreparedStatement psUpdate = conn.prepareStatement("UPDATE bookings SET booking_status = 'Paid' WHERE booking_id = ?")) {
                psUpdate.setInt(1, bookingId);
                psUpdate.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public static boolean addPaymentForExistingBooking(int bookingId, double amount, String method) {
        String paymentQuery = "INSERT INTO payments (booking_id, amount_paid, payment_method, payment_date) VALUES (?, ?, ?, ?)";
        String updateBookingStatus = "UPDATE bookings SET booking_status = 'Paid' WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement psPayment = conn.prepareStatement(paymentQuery)) {
                psPayment.setInt(1, bookingId);
                psPayment.setDouble(2, amount);
                psPayment.setString(3, method);
                psPayment.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
                psPayment.executeUpdate();
            }

            try (PreparedStatement psUpdate = conn.prepareStatement(updateBookingStatus)) {
                psUpdate.setInt(1, bookingId);
                psUpdate.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

}
