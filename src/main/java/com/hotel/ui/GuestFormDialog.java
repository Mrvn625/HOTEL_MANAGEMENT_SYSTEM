package com.hotel.ui;

import com.hotel.dao.GuestDAO;
import com.hotel.model.Guest;

import javax.swing.*;
import java.awt.*;

public class GuestFormDialog extends JDialog {

    private JTextField txtFirstName, txtLastName, txtPhone, txtEmail, txtAddress, txtNationality, txtIdType, txtIdNumber;
    private JButton btnSave, btnCancel;
    private boolean saved = false;
    private Guest guest;

    public GuestFormDialog(Guest guest) {
        this.guest = guest;
        setTitle(guest == null ? "Add Guest" : "Update Guest");
        setSize(400, 450);
        setModal(true);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtFirstName = new JTextField();
        txtLastName = new JTextField();
        txtPhone = new JTextField();
        txtEmail = new JTextField();
        txtAddress = new JTextField();
        txtNationality = new JTextField();
        txtIdType = new JTextField();
        txtIdNumber = new JTextField();

        if (guest != null) {
            txtFirstName.setText(guest.getFirstName());
            txtLastName.setText(guest.getLastName());
            txtPhone.setText(guest.getPhone());
            txtEmail.setText(guest.getEmail());
            txtAddress.setText(guest.getAddress());
            txtNationality.setText(guest.getNationality());
            txtIdType.setText(guest.getIdProofType());
            txtIdNumber.setText(guest.getIdProofNumber());
        }

        int row = 0;
        addField("First Name:", txtFirstName, gbc, row++);
        addField("Last Name:", txtLastName, gbc, row++);
        addField("Phone:", txtPhone, gbc, row++);
        addField("Email:", txtEmail, gbc, row++);
        addField("Address:", txtAddress, gbc, row++);
        addField("Nationality:", txtNationality, gbc, row++);
        addField("ID Type:", txtIdType, gbc, row++);
        addField("ID Number:", txtIdNumber, gbc, row++);

        btnSave = new JButton("Save");
        btnCancel = new JButton("Cancel");

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        add(btnPanel, gbc);

        btnSave.addActionListener(e -> saveGuest());
        btnCancel.addActionListener(e -> dispose());
    }

    private void addField(String label, JTextField field, GridBagConstraints gbc, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        field.setPreferredSize(new Dimension(200, 28));
        add(field, gbc);
    }

    private void saveGuest() {
        String firstName = txtFirstName.getText().trim();
        String lastName = txtLastName.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String address = txtAddress.getText().trim();
        String nationality = txtNationality.getText().trim();
        String idType = txtIdType.getText().trim();
        String idNumber = txtIdNumber.getText().trim();

        if (firstName.isEmpty() || lastName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "First and Last name are required!");
            return;
        }

        if (guest == null) {
            Guest newGuest = new Guest(0, firstName, lastName, phone, email, address, nationality, idType, idNumber);
            if (GuestDAO.addGuest(newGuest)) {
                saved = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add guest!");
            }
        } else {
            guest.setFirstName(firstName);
            guest.setLastName(lastName);
            guest.setPhone(phone);
            guest.setEmail(email);
            guest.setAddress(address);
            guest.setNationality(nationality);
            guest.setIdProofType(idType);
            guest.setIdProofNumber(idNumber);
            if (GuestDAO.updateGuest(guest)) {
                saved = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update guest!");
            }
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
