package com.hotel.ui;

import com.hotel.dao.StaffDAO;
import com.hotel.model.Staff;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class StaffForm extends JFrame {
    private JTextField txtUsername, txtFullName;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;
    private JButton btnSave;

    public StaffForm() {
        setTitle("Staff Management");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5, 2, 10, 10));

        txtUsername = new JTextField();
        txtFullName = new JTextField();
        txtPassword = new JPasswordField();
        cmbRole = new JComboBox<>(new String[]{"Manager", "Receptionist", "Admin"});
        btnSave = new JButton("Save Staff");

        add(new JLabel("Username:")); add(txtUsername);
        add(new JLabel("Full Name:")); add(txtFullName);
        add(new JLabel("Password:")); add(txtPassword);
        add(new JLabel("Role:")); add(cmbRole);
        add(new JLabel()); add(btnSave);

        btnSave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveStaff();
            }
        });

        setVisible(true);
    }

    private void saveStaff() {
        String username = txtUsername.getText();
        String fullName = txtFullName.getText();
        String password = new String(txtPassword.getPassword());
        String role = (String) cmbRole.getSelectedItem();

        Staff staff = new Staff(username, password, fullName, role);
        boolean saved = StaffDAO.addStaff(staff);

        if (saved) {
            JOptionPane.showMessageDialog(this, "Staff added successfully!");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add staff. Username might exist.");
        }
    }
}
