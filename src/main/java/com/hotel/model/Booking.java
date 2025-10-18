package com.hotel.model;

import java.time.LocalDate;

public class Booking {
    private final int bookingId;
    private int guestId;
    private int roomId;
    private int numOfGuests;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private double totalBill;
    private String status;

    // Constructor with bookingId (for retrieving from DB)
    public Booking(int bookingId, int guestId, int roomId, int numOfGuests,
                   LocalDate checkInDate, LocalDate checkOutDate,
                   double totalBill, String status) {
        this.bookingId = bookingId;
        this.guestId = guestId;
        this.roomId = roomId;
        this.numOfGuests = numOfGuests;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.totalBill = totalBill;
        this.status = status;
    }

    // Constructor without bookingId (for new booking creation)
    public Booking(int guestId, int roomId, int numOfGuests,
                   LocalDate checkInDate, LocalDate checkOutDate,
                   double totalBill, String status) {
        this(0, guestId, roomId, numOfGuests, checkInDate, checkOutDate, totalBill, status);
    }

    public int getBookingId() { return bookingId; }
    public int getGuestId() { return guestId; }
    public int getRoomId() { return roomId; }
    public int getNumOfGuests() { return numOfGuests; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public double getTotalBill() { return totalBill; }
    public String getStatus() { return status; }

    public void setGuestId(int guestId) { this.guestId = guestId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }
    public void setNumOfGuests(int numOfGuests) { this.numOfGuests = numOfGuests; }
    public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = checkInDate; }
    public void setCheckOutDate(LocalDate checkOutDate) { this.checkOutDate = checkOutDate; }
    public void setTotalBill(double totalBill) { this.totalBill = totalBill; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Booking #" + bookingId + " - Room " + roomId + " (" + status + ")";
    }
}
