package com.hotel.ui;

import com.hotel.dao.StaffDAO;
import com.hotel.model.Staff;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class StaffManagementPanel extends JPanel {
    private JTable staffTable;
    private DefaultTableModel tableModel;
    private JButton btnAdd, btnEdit, btnDelete;

    public StaffManagementPanel() {
        setLayout(new BorderLayout(10, 10));

        // Table setup
        tableModel = new DefaultTableModel(new String[]{"ID", "Username", "Full Name", "Role"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        staffTable = new JTable(tableModel);
        staffTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(staffTable), BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnAdd = new JButton("Add Staff");
        btnEdit = new JButton("Edit Staff");
        btnDelete = new JButton("Delete Staff");

        btnPanel.add(btnAdd);
        btnPanel.add(btnEdit);
        btnPanel.add(btnDelete);
        add(btnPanel, BorderLayout.SOUTH);

        // Load staff
        loadStaff();

        // Button actions
        btnAdd.addActionListener(e -> new StaffFormWrapper(this, null));
        btnEdit.addActionListener(e -> editSelectedStaff());
        btnDelete.addActionListener(e -> deleteSelectedStaff());
    }

    // Load staff into table
    public void loadStaff() {
        tableModel.setRowCount(0);
        List<Staff> staffList = StaffDAO.getAllStaff();
        for (Staff s : staffList) {
            tableModel.addRow(new Object[]{s.getStaffId(), s.getUsername(), s.getFullName(), s.getRole()});
        }
    }

    // Edit staff
    private void editSelectedStaff() {
        int selectedRow = staffTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a staff member to edit!");
            return;
        }

        int staffId = (int) tableModel.getValueAt(selectedRow, 0);
        String username = (String) tableModel.getValueAt(selectedRow, 1);
        String fullName = (String) tableModel.getValueAt(selectedRow, 2);
        String role = (String) tableModel.getValueAt(selectedRow, 3);

        Staff staff = new Staff(username, "", fullName, role);
        staff.setStaffId(staffId);

        new StaffFormWrapper(this, staff);
    }

    // Delete staff
    private void deleteSelectedStaff() {
        int selectedRow = staffTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a staff member to delete!");
            return;
        }

        int staffId = (int) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this staff?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean deleted = StaffDAO.deleteStaff(staffId);
            if (deleted) {
                JOptionPane.showMessageDialog(this, "Staff deleted successfully!");
                loadStaff();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete staff.");
            }
        }
    }

    // Inner wrapper for StaffForm to handle add/edit
    private class StaffFormWrapper extends JFrame {
        private JTextField txtUsername, txtFullName;
        private JPasswordField txtPassword;
        private JComboBox<String> cmbRole;
        private JButton btnSave;
        private Staff editingStaff;

        public StaffFormWrapper(StaffManagementPanel parent, Staff staff) {
            this.editingStaff = staff;

            setTitle(staff == null ? "Add Staff" : "Edit Staff");
            setSize(400, 300);
            setLocationRelativeTo(null);
            setLayout(new GridLayout(5, 2, 10, 10));
            setResizable(false);

            txtUsername = new JTextField();
            txtFullName = new JTextField();
            txtPassword = new JPasswordField();
            cmbRole = new JComboBox<>(new String[]{"Manager", "Receptionist", "Admin"});
            btnSave = new JButton(staff == null ? "Add Staff" : "Update Staff");

            add(new JLabel("Username:")); add(txtUsername);
            add(new JLabel("Full Name:")); add(txtFullName);
            add(new JLabel("Password:")); add(txtPassword);
            add(new JLabel("Role:")); add(cmbRole);
            add(new JLabel()); add(btnSave);

            if (staff != null) {
                txtUsername.setText(staff.getUsername());
                txtFullName.setText(staff.getFullName());
                cmbRole.setSelectedItem(staff.getRole());
            }

            btnSave.addActionListener(e -> {
                String username = txtUsername.getText().trim();
                String fullName = txtFullName.getText().trim();
                String password = new String(txtPassword.getPassword()).trim();
                String role = (String) cmbRole.getSelectedItem();

                if (username.isEmpty() || fullName.isEmpty() || role.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill all required fields!");
                    return;
                }

                if (editingStaff == null) { // Add new staff
                    Staff newStaff = new Staff(username, password, fullName, role);
                    boolean added = StaffDAO.addStaff(newStaff);
                    if (added) {
                        JOptionPane.showMessageDialog(this, "Staff added successfully!");
                        parent.loadStaff();
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to add staff. Username might exist.");
                    }
                } else { // Update existing staff
                    editingStaff.setUsername(username);
                    editingStaff.setFullName(fullName);
                    editingStaff.setRole(role);

                    boolean updated = StaffDAO.updateStaff(editingStaff, password.isEmpty() ? null : password);
                    if (updated) {
                        JOptionPane.showMessageDialog(this, "Staff updated successfully!");
                        parent.loadStaff();
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to update staff.");
                    }
                }
            });

            setVisible(true);
        }
    }
}
