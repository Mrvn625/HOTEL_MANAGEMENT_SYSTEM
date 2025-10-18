package com.hotel.dao;

import com.hotel.model.Staff;
import com.hotel.util.DBConnection;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StaffDAO {

    // Add new staff with hashed password
    public static boolean addStaff(Staff staff) {
        String sql = "INSERT INTO Staff(username, password_hash, full_name, job_role) VALUES(?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String hashed = BCrypt.hashpw(staff.getPassword(), BCrypt.gensalt());
            ps.setString(1, staff.getUsername());
            ps.setString(2, hashed);
            ps.setString(3, staff.getFullName());
            ps.setString(4, staff.getRole());
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Authenticate staff login
    public static Staff authenticate(String username, String password) {
        String sql = "SELECT * FROM Staff WHERE username=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String hash = rs.getString("password_hash");
                if (BCrypt.checkpw(password, hash)) {
                    Staff staff = new Staff(
                            rs.getString("username"),
                            password, // store plain password temporarily
                            rs.getString("full_name"),
                            rs.getString("job_role")
                    );
                    staff.setStaffId(rs.getInt("staff_id"));
                    return staff;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Get all staff members
    public static List<Staff> getAllStaff() {
        List<Staff> staffList = new ArrayList<>();
        String sql = "SELECT * FROM Staff";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Staff s = new Staff(
                        rs.getString("username"),
                        "", // password not returned for security
                        rs.getString("full_name"),
                        rs.getString("job_role")
                );
                s.setStaffId(rs.getInt("staff_id"));
                staffList.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return staffList;
    }

    // Update staff info, optionally updating password
    public static boolean updateStaff(Staff staff, String newPassword) {
        String sql;
        boolean updatePassword = newPassword != null && !newPassword.isEmpty();

        if (updatePassword) {
            sql = "UPDATE Staff SET username=?, password_hash=?, full_name=?, job_role=? WHERE staff_id=?";
        } else {
            sql = "UPDATE Staff SET username=?, full_name=?, job_role=? WHERE staff_id=?";
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, staff.getUsername());
            int index = 2;
            if (updatePassword) {
                String hashed = BCrypt.hashpw(newPassword, BCrypt.gensalt());
                ps.setString(2, hashed);
                ps.setString(3, staff.getFullName());
                ps.setString(4, staff.getRole());
                ps.setInt(5, staff.getStaffId());
            } else {
                ps.setString(2, staff.getFullName());
                ps.setString(3, staff.getRole());
                ps.setInt(4, staff.getStaffId());
            }

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete staff by ID
    public static boolean deleteStaff(int staffId) {
        String sql = "DELETE FROM Staff WHERE staff_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, staffId);
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
