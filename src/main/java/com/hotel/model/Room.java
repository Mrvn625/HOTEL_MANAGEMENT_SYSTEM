package com.hotel.model;

public class Room {
    private int roomId;
    private String roomNumber;
    private String categoryName;
    private String roomStatus;


    public Room(int roomId, String roomNumber, String categoryName, String roomStatus) {
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.categoryName = categoryName;
        this.roomStatus = roomStatus;

    }

    public int getRoomId() { return roomId; }
    public String getRoomNumber() { return roomNumber; }
    public String getCategoryName() { return categoryName; }
    public String getRoomStatus() { return roomStatus; }


    @Override
    public String toString() {
        return roomNumber + " (" + categoryName + ")";
    }
}
