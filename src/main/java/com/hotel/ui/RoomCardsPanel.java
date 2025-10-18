package com.hotel.ui;

import com.hotel.dao.BookingDAO;
import com.hotel.dao.PaymentDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Booking;
import com.hotel.model.Payment;
import com.hotel.model.Room;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class RoomCardsPanel extends JPanel {

    private JPanel cardsPanel;
    private JComboBox<String> floorDropdown;

    public RoomCardsPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Top panel with floor selector
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(Color.WHITE);

        JLabel lblFloor = new JLabel("Select Floor:");
        lblFloor.setFont(new Font("Inter", Font.BOLD, 16));
        lblFloor.setForeground(new Color(0, 102, 51));
        topPanel.add(lblFloor);

        floorDropdown = new JComboBox<>(new String[]{"Ground", "1st", "2nd", "3rd"});
        floorDropdown.setFont(new Font("Inter", Font.PLAIN, 14));
        floorDropdown.setBackground(new Color(204, 255, 204));
        floorDropdown.setForeground(new Color(0, 51, 0));
        floorDropdown.addActionListener(e -> loadRooms());
        topPanel.add(floorDropdown);

        add(topPanel, BorderLayout.NORTH);

        // Cards panel
        cardsPanel = new JPanel(new GridLayout(0, 4, 20, 20));
        cardsPanel.setBackground(Color.WHITE);
        add(new JScrollPane(cardsPanel), BorderLayout.CENTER);

        loadRooms();
    }

    // Public method to refresh the panel externally
    public void refresh() {
        loadRooms();
    }

    public void loadRooms() {
        cardsPanel.removeAll();

        String selectedFloor = (String) floorDropdown.getSelectedItem();
        List<Room> rooms = RoomDAO.getAllRooms();
        List<Booking> allBookings = BookingDAO.getAllBookings();

        for (Room room : rooms) {
            String roomPrefix = room.getRoomNumber().substring(0, 1);
            if (!selectedFloor.equals("Ground") && !roomPrefix.equals(String.valueOf(floorDropdown.getSelectedIndex())))
                continue;
            if (selectedFloor.equals("Ground") && !roomPrefix.equals("0")) continue;

            JPanel card = createRoomCard(room, allBookings);
            cardsPanel.add(card);
        }

        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private JPanel createRoomCard(Room room, List<Booking> allBookings) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Booking booking = BookingDAO.getAllBookings().stream()
                        .filter(b -> b.getRoomId() == room.getRoomId())
                        .findFirst().orElse(null);

                Color startColor = new Color(0, 255, 50); // default green
                Color endColor = startColor;

                if (booking != null) {
                    Payment payment = PaymentDAO.getPaymentByBookingId(booking.getBookingId());
                    if (payment != null) {
                        startColor = new Color(144, 209, 144, 242); // red for paid
                        endColor = new Color(19, 253, 31);
                    } else {
                        startColor = new Color(255, 0, 0); // orange/yellow for booked but not paid
                        endColor = new Color(255, 0, 0);
                    }
                }



                g2.setPaint(new GradientPaint(0, 0, startColor, 0, getHeight(), endColor));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        };

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(10, 10, 10, 10));
        card.setOpaque(false);

        JLabel lblRoomNumber = new JLabel("Room: " + room.getRoomNumber());
        lblRoomNumber.setFont(new Font("Inter", Font.BOLD, 16));
        lblRoomNumber.setForeground(Color.DARK_GRAY);

        JLabel lblCategory = new JLabel("Category: " + room.getCategoryName());
        lblCategory.setFont(new Font("Inter", Font.PLAIN, 14));
        lblCategory.setForeground(Color.BLACK);

        Booking booking = allBookings.stream()
                .filter(b -> b.getRoomId() == room.getRoomId())
                .findFirst().orElse(null);

        JLabel lblCheckIn = new JLabel("Check-in: " + (booking != null ? booking.getCheckInDate() : "-"));
        JLabel lblCheckOut = new JLabel("Check-out: " + (booking != null ? booking.getCheckOutDate() : "-"));
        lblCheckIn.setFont(new Font("Inter", Font.PLAIN, 13));
        lblCheckOut.setFont(new Font("Inter", Font.PLAIN, 13));
        lblCheckIn.setForeground(Color.DARK_GRAY);
        lblCheckOut.setForeground(Color.DARK_GRAY);

        card.add(lblRoomNumber);
        card.add(lblCategory);
        card.add(lblCheckIn);
        card.add(lblCheckOut);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        btnPanel.setOpaque(false);

        JButton btnBook = new JButton("Book");
        JButton btnCancel = new JButton("Cancel");

        btnBook.setFocusPainted(false);
        btnBook.setBackground(new Color(102, 153, 255));
        btnBook.setForeground(Color.WHITE);

        btnCancel.setFocusPainted(false);
        btnCancel.setBackground(new Color(220, 53, 69));
        btnCancel.setForeground(Color.WHITE);

        btnBook.addActionListener((ActionEvent e) -> {
            if (booking == null) {
                BookingForm form = new BookingForm(RoomCardsPanel.this); // constructor receives the panel
            } else {
                JOptionPane.showMessageDialog(RoomCardsPanel.this, "Room already booked!");
            }
        });


        btnCancel.addActionListener((ActionEvent e) -> {
            if (booking != null) {
                int confirm = JOptionPane.showConfirmDialog(
                        RoomCardsPanel.this,
                        "Are you sure you want to cancel the booking for room " + room.getRoomNumber() + "?",
                        "Confirm Cancel",
                        JOptionPane.YES_NO_OPTION
                );

                if (confirm == JOptionPane.YES_OPTION) {
                    boolean deleted = BookingDAO.forceDeleteBooking(booking.getBookingId());
                    if (deleted) {
                        JOptionPane.showMessageDialog(RoomCardsPanel.this,
                                "Booking canceled for room " + room.getRoomNumber());
                        loadRooms(); // refresh UI to green
                    } else {
                        JOptionPane.showMessageDialog(RoomCardsPanel.this,
                                "Failed to cancel booking. Please try again.");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(RoomCardsPanel.this, "No booking to cancel!");
            }
        });

        btnPanel.add(btnBook);
        btnPanel.add(btnCancel);
        card.add(Box.createVerticalGlue());
        card.add(btnPanel);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setCursor(new Cursor(Cursor.HAND_CURSOR));
                card.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
            }
        });

        return card;
    }
}
