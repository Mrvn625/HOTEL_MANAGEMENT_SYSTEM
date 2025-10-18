package com.hotel.ui;

import com.hotel.dao.BookingDAO;
import com.hotel.dao.PaymentDAO;
import com.hotel.model.Booking;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import static com.hotel.dao.BookingDAO.addPaymentForExistingBooking;

public class PaymentPanel extends JPanel {
    private JTable tblBookings;
    private DefaultTableModel tableModel;
    private JButton btnPay;
    private JTextField txtSearch;

    public PaymentPanel() {
        setLayout(new BorderLayout(10, 10));

        // Top search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        txtSearch = new JTextField(20);
        searchPanel.add(txtSearch);
        add(searchPanel, BorderLayout.NORTH);

        // Table columns
        String[] columns = {"Booking ID", "Guest ID", "Room ID", "Check-In", "Check-Out", "Total Bill", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // prevent editing
            }
        };
        tblBookings = new JTable(tableModel);
        tblBookings.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblBookings.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                String status = (String) table.getValueAt(row, 6);
                if ("Paid".equalsIgnoreCase(status)) {
                    c.setBackground(new Color(255, 102, 102)); // light red for paid
                    c.setForeground(Color.BLACK);
                } else {
                    if (isSelected) {
                        c.setBackground(table.getSelectionBackground());
                        c.setForeground(table.getSelectionForeground());
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }

                return c;
            }
        });

        add(new JScrollPane(tblBookings), BorderLayout.CENTER);

        // Pay button
        btnPay = new JButton("Process Payment");
        btnPay.setBackground(new Color(40, 167, 69));
        btnPay.setForeground(Color.WHITE);
        btnPay.setFocusPainted(false);
        btnPay.addActionListener(e -> processSelectedPayment());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(btnPay);
        add(bottomPanel, BorderLayout.SOUTH);

        // Load all confirmed bookings
        loadPendingBookings();

        // Table row selection listener to enable/disable button
        tblBookings.getSelectionModel().addListSelectionListener(e -> updatePayButton());

        // Live search/filter
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
        });
    }

    private void loadPendingBookings() {
        tableModel.setRowCount(0);
        // Fetch both Confirmed and Paid bookings
        List<Booking> bookings = BookingDAO.getBookingsByStatus("Confirmed");
        bookings.addAll(BookingDAO.getBookingsByStatus("Paid"));
        bookings.addAll(BookingDAO.getBookingsByStatus("Cancelled")); // ✅ include cancelled


        for (Booking b : bookings) {
            tableModel.addRow(new Object[]{
                    b.getBookingId(),
                    b.getGuestId(),
                    b.getRoomId(),
                    b.getCheckInDate(),
                    b.getCheckOutDate(),
                    b.getTotalBill(),
                    b.getStatus()
            });
        }
        updatePayButton();
    }

    private void filterTable() {
        String query = txtSearch.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        List<Booking> bookings = BookingDAO.getBookingsByStatus("Confirmed");
        for (Booking b : bookings) {
            String combined = b.getBookingId() + " " + b.getGuestId() + " " + b.getRoomId();
            if (combined.toLowerCase().contains(query)) {
                tableModel.addRow(new Object[]{
                        b.getBookingId(),
                        b.getGuestId(),
                        b.getRoomId(),
                        b.getCheckInDate(),
                        b.getCheckOutDate(),
                        b.getTotalBill(),
                        b.getStatus()
                });
            }
        }
        updatePayButton();
    }

    private void updatePayButton() {
        int selectedRow = tblBookings.getSelectedRow();
        if (selectedRow == -1) {
            btnPay.setEnabled(false);
        } else {
            String status = (String) tableModel.getValueAt(selectedRow, 6);
            btnPay.setEnabled(!status.equalsIgnoreCase("Paid"));
        }
    }
    private void processSelectedPayment() {
        int selectedRow = tblBookings.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a booking to process payment!");
            return;
        }

        int bookingId = (int) tableModel.getValueAt(selectedRow, 0);
        double totalBill = (double) tableModel.getValueAt(selectedRow, 5);

        String input = JOptionPane.showInputDialog(this,
                "Enter payment amount (≤ " + totalBill + "):",
                totalBill);
        if (input == null) return;

        double amount;
        try {
            amount = Double.parseDouble(input);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid numeric amount!");
            return;
        }

        if (amount <= 0 || amount > totalBill) {
            JOptionPane.showMessageDialog(this, "Amount must be positive and ≤ total bill!");
            return;
        }

        String method = (String) JOptionPane.showInputDialog(
                this,
                "Select payment method:",
                "Payment Method",
                JOptionPane.QUESTION_MESSAGE,
                null,
                new String[]{"Cash", "Card", "Online"},
                "Cash"
        );
        if (method == null) return;

        boolean success = BookingDAO.addPaymentForExistingBooking(bookingId, amount, method);
        if (success) {
            JOptionPane.showMessageDialog(this, "Payment successful!");
            loadPendingBookings(); // reload table to reflect Paid status
        } else {
            JOptionPane.showMessageDialog(this, "Payment failed. Try again.");
        }
    }

}
