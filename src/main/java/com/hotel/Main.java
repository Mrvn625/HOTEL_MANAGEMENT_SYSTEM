package com.hotel;

import com.hotel.ui.LoginForm;
import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Launch GUI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            // Optional: Set FlatLaf theme
            try {
                FlatDarkLaf.setup();
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            LoginForm loginForm = new LoginForm();
            loginForm.setVisible(true);
        });
    }
}
