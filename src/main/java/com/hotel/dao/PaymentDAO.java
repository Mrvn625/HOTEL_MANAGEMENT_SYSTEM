package com.hotel.dao;

import com.hotel.model.Payment;
import com.hotel.util.DBConnection;

import java.sql.*;
import java.util.Date;

public class PaymentDAO {

    public boolean addPayment(Payment payment) {
        String query = "INSERT INTO payments (booking_id, amount_paid, payment_method, payment_date) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, payment.getBookingId());
            ps.setDouble(2, payment.getAmount());
            ps.setString(3, payment.getPaymentMode());
            ps.setTimestamp(4, new Timestamp(payment.getPaymentDate().getTime()));

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean makePayment(int bookingId, double amount, String method) {
        Payment payment = new Payment();
        payment.setBookingId(bookingId);
        payment.setAmount(amount);
        payment.setPaymentMode(method);
        payment.setPaymentDate(new Date());

        PaymentDAO dao = new PaymentDAO();
        boolean added = dao.addPayment(payment);

        if (added) {
            return BookingDAO.updateBookingStatus(bookingId, "Paid");
        }
        return false;
    }

    public static Payment getPaymentByBookingId(int bookingId) {
        String query = "SELECT * FROM payments WHERE booking_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Payment payment = new Payment();
                payment.setPaymentId(rs.getInt("payment_id"));
                payment.setBookingId(rs.getInt("booking_id"));
                payment.setAmount(rs.getDouble("amount_paid")); // match column name
                payment.setPaymentDate(rs.getTimestamp("payment_date"));
                payment.setPaymentMode(rs.getString("payment_method"));
                return payment;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
