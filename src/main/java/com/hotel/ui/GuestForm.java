package com.hotel.ui;

import com.hotel.dao.GuestDAO;
import com.hotel.model.Guest;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class GuestForm extends JFrame {
    private JTextField txtFirstName, txtLastName, txtPhone, txtEmail, txtAddress, txtNationality, txtIdType, txtIdNumber;
    private JButton btnSave;

    public GuestForm() {
        setTitle("Guest Management");
        setSize(400, 450);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(9, 2, 10, 10));

        txtFirstName = new JTextField();
        txtLastName = new JTextField();
        txtPhone = new JTextField();
        txtEmail = new JTextField();
        txtAddress = new JTextField();
        txtNationality = new JTextField();
        txtIdType = new JTextField();
        txtIdNumber = new JTextField();
        btnSave = new JButton("Save Guest");

        add(new JLabel("First Name:")); add(txtFirstName);
        add(new JLabel("Last Name:")); add(txtLastName);
        add(new JLabel("Phone:")); add(txtPhone);
        add(new JLabel("Email:")); add(txtEmail);
        add(new JLabel("Address:")); add(txtAddress);
        add(new JLabel("Nationality:")); add(txtNationality);
        add(new JLabel("ID Type:")); add(txtIdType);
        add(new JLabel("ID Number:")); add(txtIdNumber);
        add(new JLabel()); add(btnSave);

        btnSave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveGuest();
            }
        });

        setVisible(true);
    }

    private void saveGuest() {
        Guest guest = new Guest(
                txtFirstName.getText(),
                txtLastName.getText(),
                txtPhone.getText(),
                txtEmail.getText(),
                txtAddress.getText(),
                txtNationality.getText(),
                txtIdType.getText(),
                txtIdNumber.getText()
        );

        boolean saved = GuestDAO.addGuest(guest);
        if (saved) {
            JOptionPane.showMessageDialog(this, "Guest saved successfully!");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save guest. Check input or duplicates.");
        }
    }
}
