package com.hotel.dao;

import com.hotel.model.Room;
import com.hotel.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    public static List<Room> getAllRooms() {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT r.room_id, r.room_number, r.room_status, c.category_name " +
                "FROM Rooms r JOIN RoomCategory c ON r.category_id = c.category_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                rooms.add(new Room(
                        rs.getInt("room_id"),
                        rs.getString("room_number"),
                        rs.getString("category_name"),
                        rs.getString("room_status")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return rooms;
    }

    public static void updateRoomStatus(int roomId, String status) {
        String sql = "UPDATE Rooms SET room_status=? WHERE room_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, roomId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static double getRoomBasePrice(String roomNumber) {
        String sql = "SELECT c.base_price FROM Rooms r JOIN RoomCategory c ON r.category_id = c.category_id WHERE r.room_number=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roomNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble("base_price");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public static List<Room> getRoomsByFloor(int floorNumber) {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT r.room_id, r.room_number, r.room_status, c.category_name, r.floor_number " +
                "FROM Rooms r JOIN RoomCategory c ON r.category_id = c.category_id " +
                "WHERE r.floor_number = ? ORDER BY r.room_number";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, floorNumber);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                rooms.add(new Room(
                        rs.getInt("room_id"),
                        rs.getString("room_number"),
                        rs.getString("category_name"),
                        rs.getString("room_status")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return rooms;
    }
}
