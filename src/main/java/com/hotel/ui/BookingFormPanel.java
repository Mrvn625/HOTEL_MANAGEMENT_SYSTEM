package com.hotel.ui;

import com.hotel.dao.BookingDAO;
import com.hotel.dao.GuestDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Booking;
import com.hotel.model.Guest;
import com.hotel.model.Room;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class BookingFormPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh;
    private JTabbedPane tabbedPane;
    private RoomCardsPanel roomCardsPanel;

    public BookingFormPanel(RoomCardsPanel roomCardsPanel) {
        this.roomCardsPanel = roomCardsPanel;
        setLayout(new BorderLayout(10, 10));

        // Top control panel
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        btnAdd = createButton("Add Booking", new Color(0, 123, 255));
        btnEdit = createButton("Edit Booking", new Color(40, 167, 69));
        btnDelete = createButton("Delete Booking", new Color(220, 53, 69));
        btnRefresh = createButton("Refresh", new Color(108, 117, 125));

        controlPanel.add(btnAdd);
        controlPanel.add(btnEdit);
        controlPanel.add(btnDelete);
        controlPanel.add(btnRefresh);
        add(controlPanel, BorderLayout.NORTH);

        // Tabs for statuses
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Pending", null);
        tabbedPane.addTab("Confirmed", null);
        tabbedPane.addTab("Paid", null);
        tabbedPane.addTab("Cancelled", null);
        add(tabbedPane, BorderLayout.CENTER);

        // Table setup
        String[] columns = {"Booking ID", "Guest", "Room", "Guests", "Check-In", "Check-Out", "Total Bill", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        // Center some columns
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(center);
        table.getColumnModel().getColumn(3).setCellRenderer(center);
        table.getColumnModel().getColumn(6).setCellRenderer(center);

        // Status color coding
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected && column == 7) {
                    String status = (String) value;
                    switch (status) {
                        case "Confirmed": c.setBackground(new Color(0, 123, 255)); c.setForeground(Color.WHITE); break;
                        case "Pending": c.setBackground(new Color(255, 193, 7)); c.setForeground(Color.BLACK); break;
                        case "Paid": c.setBackground(new Color(40, 167, 69)); c.setForeground(Color.WHITE); break;
                        case "Cancelled": c.setBackground(new Color(220, 53, 69)); c.setForeground(Color.WHITE); break;
                        default: c.setBackground(Color.WHITE); c.setForeground(Color.BLACK);
                    }
                } else if (!isSelected) {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        });

        add(new JScrollPane(table), BorderLayout.SOUTH);

        // Button actions
        btnAdd.addActionListener(e -> new BookingForm(roomCardsPanel));

        btnRefresh.addActionListener(e -> loadBookings());

        btnDelete.addActionListener(e -> deleteSelectedBooking());

        btnEdit.addActionListener(e -> editSelectedBooking());

        // Load initial data
        loadBookings();

        tabbedPane.addChangeListener(e -> loadBookings());
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) { btn.setBackground(bg.darker()); }
            public void mouseExited(MouseEvent evt) { btn.setBackground(bg); }
        });
        return btn;
    }

    private void loadBookings() {
        tableModel.setRowCount(0);
        String status = tabbedPane.getTitleAt(tabbedPane.getSelectedIndex());
        List<Booking> bookings = BookingDAO.getBookingsByStatus(status);

        for (Booking b : bookings) {
            Guest guest = GuestDAO.getAllGuests().stream()
                    .filter(g -> g.getGuestId() == b.getGuestId()).findFirst().orElse(null);
            Room room = RoomDAO.getAllRooms().stream()
                    .filter(r -> r.getRoomId() == b.getRoomId()).findFirst().orElse(null);
            tableModel.addRow(new Object[]{
                    b.getBookingId(),
                    guest != null ? guest.toString() : "Unknown",
                    room != null ? room.getRoomNumber() : "Unknown",
                    b.getNumOfGuests(),
                    b.getCheckInDate(),
                    b.getCheckOutDate(),
                    String.format("₹%.2f", b.getTotalBill()),
                    b.getStatus()
            });
        }

        if (roomCardsPanel != null) roomCardsPanel.loadRooms();
    }

    private void deleteSelectedBooking() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a booking to delete.");
            return;
        }

        int bookingId = (int) table.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this booking?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (BookingDAO.forceDeleteBooking(bookingId)) {
                JOptionPane.showMessageDialog(this, "Booking deleted successfully.");
                loadBookings();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete booking. Check database constraints.");
            }
        }
    }

    private void editSelectedBooking() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a booking to edit.");
            return;
        }

        int bookingId = (int) table.getValueAt(row, 0);
        Booking booking = BookingDAO.getBookingById(bookingId);
        if (booking != null) {
            new BookingForm(roomCardsPanel, booking); // new constructor for edit mode
        } else {
            JOptionPane.showMessageDialog(this, "Booking not found.");
        }
    }


}
