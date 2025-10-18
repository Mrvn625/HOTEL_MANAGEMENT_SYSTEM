package com.hotel.ui;

import com.hotel.dao.BookingDAO;
import com.hotel.dao.GuestDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Booking;
import com.hotel.model.Guest;
import com.hotel.model.Room;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class BookingForm extends JFrame {

    private JComboBox<Guest> cmbGuest;
    private JButton btnAddGuest;
    private JComboBox<Room> cmbRoom;
    private JSpinner spnNumGuests, spnCheckIn, spnCheckOut;
    private JButton btnBook;
    private boolean isEditMode = false;
    private int existingBookingId = 0;

    private RoomCardsPanel roomCardsPanel;

    public BookingForm(RoomCardsPanel roomCardsPanel) {
        this.roomCardsPanel = roomCardsPanel;

        setTitle("New Booking");
        setSize(600, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(245, 245, 245));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbGuest = new JComboBox<>();
        loadGuests();

        btnAddGuest = new JButton("+ Add Guest");
        btnAddGuest.setBackground(new Color(0, 153, 76));
        btnAddGuest.setForeground(Color.WHITE);
        btnAddGuest.setFocusPainted(false);
        btnAddGuest.setFont(new Font("Inter", Font.BOLD, 12));
        btnAddGuest.addActionListener(e -> openAddGuestDialog());

        JPanel guestPanel = new JPanel(new BorderLayout(5, 0));
        guestPanel.add(cmbGuest, BorderLayout.CENTER);
        guestPanel.add(btnAddGuest, BorderLayout.EAST);

        cmbRoom = new JComboBox<>();
        loadRooms();

        spnNumGuests = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));

        spnCheckIn = new JSpinner(new SpinnerDateModel(new Date(), null, null, java.util.Calendar.MINUTE));
        spnCheckOut = new JSpinner(new SpinnerDateModel(new Date(), null, null, java.util.Calendar.MINUTE));
        spnCheckIn.setEditor(new JSpinner.DateEditor(spnCheckIn, "yyyy-MM-dd HH:mm"));
        spnCheckOut.setEditor(new JSpinner.DateEditor(spnCheckOut, "yyyy-MM-dd HH:mm"));

        btnBook = new JButton("Book Room");
        btnBook.setBackground(new Color(102, 153, 255));
        btnBook.setForeground(Color.WHITE);
        btnBook.setFocusPainted(false);
        btnBook.setFont(new Font("Inter", Font.BOLD, 14));
        btnBook.addActionListener(e -> bookRoomAction());

        JLabel lblGuest = new JLabel("Select Guest:");
        JLabel lblRoom = new JLabel("Select Room:");
        JLabel lblNumGuests = new JLabel("Number of Guests:");
        JLabel lblCheckIn = new JLabel("Check-in Date & Time:");
        JLabel lblCheckOut = new JLabel("Check-out Date & Time:");

        for (JLabel lbl : List.of(lblGuest, lblRoom, lblNumGuests, lblCheckIn, lblCheckOut)) {
            lbl.setForeground(Color.DARK_GRAY);
        }

        gbc.gridx = 0; gbc.gridy = 0; mainPanel.add(lblGuest, gbc);
        gbc.gridx = 1; mainPanel.add(guestPanel, gbc);
        gbc.gridx = 0; gbc.gridy = 1; mainPanel.add(lblRoom, gbc);
        gbc.gridx = 1; mainPanel.add(cmbRoom, gbc);
        gbc.gridx = 0; gbc.gridy = 2; mainPanel.add(lblNumGuests, gbc);
        gbc.gridx = 1; mainPanel.add(spnNumGuests, gbc);
        gbc.gridx = 0; gbc.gridy = 3; mainPanel.add(lblCheckIn, gbc);
        gbc.gridx = 1; mainPanel.add(spnCheckIn, gbc);
        gbc.gridx = 0; gbc.gridy = 4; mainPanel.add(lblCheckOut, gbc);
        gbc.gridx = 1; mainPanel.add(spnCheckOut, gbc);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; mainPanel.add(btnBook, gbc);

        add(mainPanel);
        setVisible(true);
    }

    public BookingForm(RoomCardsPanel roomCardsPanel, Booking bookingToEdit) {
        this(roomCardsPanel);
        setTitle("Edit Booking");

        if (bookingToEdit != null) {
            isEditMode = true;
            existingBookingId = bookingToEdit.getBookingId();

            for (int i = 0; i < cmbGuest.getItemCount(); i++) {
                if (cmbGuest.getItemAt(i).getGuestId() == bookingToEdit.getGuestId()) {
                    cmbGuest.setSelectedIndex(i);
                    break;
                }
            }

            for (int i = 0; i < cmbRoom.getItemCount(); i++) {
                if (cmbRoom.getItemAt(i).getRoomId() == bookingToEdit.getRoomId()) {
                    cmbRoom.setSelectedIndex(i);
                    break;
                }
            }

            spnNumGuests.setValue(bookingToEdit.getNumOfGuests());
            spnCheckIn.setValue(Date.from(bookingToEdit.getCheckInDate().atStartOfDay(ZoneId.systemDefault()).toInstant()));
            spnCheckOut.setValue(Date.from(bookingToEdit.getCheckOutDate().atStartOfDay(ZoneId.systemDefault()).toInstant()));

            btnBook.setText("Update Booking");
            btnBook.setBackground(new Color(255, 165, 0)); // orange
        }
    }

    private void loadRooms() {
        cmbRoom.removeAllItems();
        List<Room> rooms = RoomDAO.getAllRooms().stream()
                .filter(r -> "Available".equalsIgnoreCase(r.getRoomStatus()) ||
                        "In Progress".equalsIgnoreCase(r.getRoomStatus()))
                .sorted((r1, r2) -> r1.getRoomNumber().compareToIgnoreCase(r2.getRoomNumber()))
                .collect(Collectors.toList());
        rooms.forEach(cmbRoom::addItem);
    }

    private void loadGuests() {
        cmbGuest.removeAllItems();
        GuestDAO.getAllGuests().forEach(cmbGuest::addItem);
    }

    private void openAddGuestDialog() {
        GuestForm guestForm = new GuestForm();
        guestForm.setVisible(true);

        guestForm.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                loadGuests();
            }
        });
    }

    private void bookRoomAction() {
        Guest guest = (Guest) cmbGuest.getSelectedItem();
        Room room = (Room) cmbRoom.getSelectedItem();
        int numGuests = (int) spnNumGuests.getValue();

        if (guest == null || room == null) {
            JOptionPane.showMessageDialog(this, "Please select a guest and a room.");
            return;
        }

        LocalDateTime checkIn = ((Date) spnCheckIn.getValue()).toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime checkOut = ((Date) spnCheckOut.getValue()).toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDateTime();

        if (!checkOut.isAfter(checkIn)) {
            JOptionPane.showMessageDialog(this, "Check-out must be after check-in!");
            return;
        }

        long nights = ChronoUnit.DAYS.between(checkIn.toLocalDate(), checkOut.toLocalDate());
        double totalBill = nights * RoomDAO.getRoomBasePrice(room.getRoomNumber());

        if (isEditMode) {
            Booking updatedBooking = new Booking(
                    existingBookingId,
                    guest.getGuestId(),
                    room.getRoomId(),
                    numGuests,
                    checkIn.toLocalDate(),
                    checkOut.toLocalDate(),
                    totalBill,
                    "Pending Payment"
            );
            BookingDAO.updateBooking(updatedBooking);
            JOptionPane.showMessageDialog(this, "Booking updated successfully!");
        } else {
            Booking booking = new Booking(
                    guest.getGuestId(),
                    room.getRoomId(),
                    numGuests,
                    checkIn.toLocalDate(),
                    checkOut.toLocalDate(),
                    totalBill,
                    "Pending Payment"
            );
            int bookingId = BookingDAO.createBooking(booking);
            if (bookingId <= 0) {
                JOptionPane.showMessageDialog(this, "Booking creation failed!");
                return;
            }
            Booking booked = new Booking(
                    bookingId,
                    booking.getGuestId(),
                    booking.getRoomId(),
                    booking.getNumOfGuests(),
                    booking.getCheckInDate(),
                    booking.getCheckOutDate(),
                    booking.getTotalBill(),
                    booking.getStatus()
            );
            RoomDAO.updateRoomStatus(room.getRoomId(), "In Progress");
            JOptionPane.showMessageDialog(this, "Booking successful!");
            new PaymentForm(booking, roomCardsPanel);
        }

        if (roomCardsPanel != null) roomCardsPanel.refresh();
        dispose();
    }
}
