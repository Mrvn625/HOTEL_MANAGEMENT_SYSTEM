package com.hotel.util;

import java.sql.Connection;

public class DBTest {
    public static void main(String[] args) {
        try (Connection c = DBConnection.getConnection()) {
            System.out.println("Connected: " + (c != null && !c.isClosed()));
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}
