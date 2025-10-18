package com.hotel.ui;

import com.hotel.dao.BookingDAO;
import com.hotel.dao.PaymentDAO;
import com.hotel.model.Booking;

import javax.swing.*;
import java.awt.*;

public class PaymentForm extends JFrame {

    private Booking booking;
    private RoomCardsPanel roomCardsPanel;

    public PaymentForm(Booking booking, RoomCardsPanel roomCardsPanel) {
        this.booking = booking;
        this.roomCardsPanel = roomCardsPanel;

        setTitle("Payment for Booking ID: " + booking.getBookingId());
        setSize(400, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblAmount = new JLabel("Amount: ₹" + booking.getTotalBill());
        panel.add(lblAmount);

        JLabel lblMethod = new JLabel("Payment Method:");
        JComboBox<String> cmbMethod = new JComboBox<>(new String[]{"Cash", "Card", "Online"});
        panel.add(lblMethod);
        panel.add(cmbMethod);

        JButton btnPay = new JButton("Pay");
        btnPay.setBackground(new Color(40, 167, 69));
        btnPay.setForeground(Color.WHITE);
        btnPay.setFocusPainted(false);

        btnPay.addActionListener(e -> {
            String method = (String) cmbMethod.getSelectedItem();
            boolean success = BookingDAO.createBookingWithPayment(booking, method);
            if (success) {
                JOptionPane.showMessageDialog(this, "Payment successful!");
                if (roomCardsPanel != null) roomCardsPanel.refresh();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Payment failed. Try again.");
            }
        });

        panel.add(btnPay);
        add(panel);
        setVisible(true);
    }
}