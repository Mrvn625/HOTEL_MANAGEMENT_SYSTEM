package com.hotel.dao;

import com.hotel.model.Guest;
import com.hotel.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class GuestDAO {

    public static boolean addGuest(Guest guest) {
        String sql = "INSERT INTO Guests(first_name, last_name, phone, email, address, nationality, id_proof_type, id_proof_number) " +
                "VALUES(?,?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, guest.getFirstName());
            ps.setString(2, guest.getLastName());
            ps.setString(3, guest.getPhone());
            ps.setString(4, guest.getEmail());
            ps.setString(5, guest.getAddress());
            ps.setString(6, guest.getNationality());
            ps.setString(7, guest.getIdProofType());
            ps.setString(8, guest.getIdProofNumber());
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean updateGuest(Guest guest) {
        String sql = "UPDATE Guests SET first_name=?, last_name=?, phone=?, email=?, address=?, nationality=?, id_proof_type=?, id_proof_number=? " +
                "WHERE guest_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, guest.getFirstName());
            ps.setString(2, guest.getLastName());
            ps.setString(3, guest.getPhone());
            ps.setString(4, guest.getEmail());
            ps.setString(5, guest.getAddress());
            ps.setString(6, guest.getNationality());
            ps.setString(7, guest.getIdProofType());
            ps.setString(8, guest.getIdProofNumber());
            ps.setInt(9, guest.getGuestId());
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteGuest(int guestId) {
        String sql = "DELETE FROM Guests WHERE guest_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, guestId);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<Guest> getAllGuests() {
        List<Guest> list = new ArrayList<>();
        String sql = "SELECT * FROM Guests";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Guest(
                        rs.getInt("guest_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address"),
                        rs.getString("nationality"),
                        rs.getString("id_proof_type"),
                        rs.getString("id_proof_number")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
