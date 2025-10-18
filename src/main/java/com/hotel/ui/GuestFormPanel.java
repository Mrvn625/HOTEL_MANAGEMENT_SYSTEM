package com.hotel.ui;

import com.hotel.dao.GuestDAO;
import com.hotel.model.Guest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class GuestFormPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JButton btnAdd, btnEdit, btnDelete;

    public GuestFormPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 245));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header
        JLabel header = new JLabel("Guest Management");
        header.setFont(new Font("Inter", Font.BOLD, 24));
        header.setForeground(new Color(30, 30, 30));
        header.setBorder(new EmptyBorder(0, 0, 15, 0));
        add(header, BorderLayout.NORTH);

        // Table setup
        tableModel = new DefaultTableModel(new String[]{
                "ID", "First Name", "Last Name", "Phone", "Email", "Nationality"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("Inter", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(102, 153, 255));
        table.setSelectionForeground(Color.WHITE);
        table.setShowHorizontalLines(false);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        rowSorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(rowSorter);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Panel: Search + Buttons
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 0));
        bottomPanel.setOpaque(false);

        // Search
        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(200, 30));
        txtSearch.setFont(new Font("Inter", Font.PLAIN, 14));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String text = txtSearch.getText().trim();
                rowSorter.setRowFilter(text.isEmpty() ? null : RowFilter.regexFilter("(?i)" + text));
            }
        });
        bottomPanel.add(txtSearch, BorderLayout.WEST);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);

        btnAdd = createButton("Add", new Color(0, 153, 76));
        btnEdit = createButton("Edit", new Color(255, 153, 0));
        btnDelete = createButton("Delete", new Color(204, 0, 0));

        btnPanel.add(btnAdd);
        btnPanel.add(btnEdit);
        btnPanel.add(btnDelete);

        bottomPanel.add(btnPanel, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        // Initially disable Edit/Delete
        btnEdit.setEnabled(false);
        btnDelete.setEnabled(false);

        // Enable buttons when row is selected
        table.getSelectionModel().addListSelectionListener(e -> {
            boolean rowSelected = table.getSelectedRow() >= 0;
            btnEdit.setEnabled(rowSelected);
            btnDelete.setEnabled(rowSelected);
        });

        // Button actions
        btnAdd.addActionListener(e -> openGuestDialog(null));
        btnEdit.addActionListener(e -> editSelectedGuest());
        btnDelete.addActionListener(e -> deleteSelectedGuest());

        // Load table data
        loadGuests();
    }

    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Inter", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { btn.setBackground(color.darker()); }
            public void mouseExited(java.awt.event.MouseEvent evt) { btn.setBackground(color); }
        });
        return btn;
    }

    private void openGuestDialog(Guest guest) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), true);
        dialog.setTitle(guest == null ? "Add Guest" : "Edit Guest");
        dialog.setLayout(new GridBagLayout());
        dialog.getContentPane().setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtFirstName = new JTextField(guest != null ? guest.getFirstName() : "");
        JTextField txtLastName = new JTextField(guest != null ? guest.getLastName() : "");
        JTextField txtPhone = new JTextField(guest != null ? guest.getPhone() : "");
        JTextField txtEmail = new JTextField(guest != null ? guest.getEmail() : "");
        JTextField txtAddress = new JTextField(guest != null ? guest.getAddress() : "");
        JTextField txtNationality = new JTextField(guest != null ? guest.getNationality() : "");
        JTextField txtIdType = new JTextField(guest != null ? guest.getIdProofType() : "");
        JTextField txtIdNumber = new JTextField(guest != null ? guest.getIdProofNumber() : "");

        String[] labels = {"First Name", "Last Name", "Phone", "Email", "Address", "Nationality", "ID Type", "ID Number"};
        JTextField[] fields = {txtFirstName, txtLastName, txtPhone, txtEmail, txtAddress, txtNationality, txtIdType, txtIdNumber};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; dialog.add(new JLabel(labels[i] + ":"), gbc);
            gbc.gridx = 1; dialog.add(fields[i], gbc);
        }

        JButton btnSave = new JButton("Save");
        btnSave.setBackground(new Color(0, 102, 204));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Inter", Font.BOLD, 14));
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridx = 0; gbc.gridy = labels.length; gbc.gridwidth = 2; dialog.add(btnSave, gbc);

        btnSave.addActionListener(e -> {
            if (txtFirstName.getText().isEmpty() || txtLastName.getText().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "First Name and Last Name are required.");
                return;
            }

            Guest newGuest = new Guest(
                    guest != null ? guest.getGuestId() : 0,
                    txtFirstName.getText(),
                    txtLastName.getText(),
                    txtPhone.getText(),
                    txtEmail.getText(),
                    txtAddress.getText(),
                    txtNationality.getText(),
                    txtIdType.getText(),
                    txtIdNumber.getText()
            );

            boolean success = (guest == null) ? GuestDAO.addGuest(newGuest) : GuestDAO.updateGuest(newGuest);
            if (success) {
                loadGuests();
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to save guest.");
            }
        });

        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void loadGuests() {
        tableModel.setRowCount(0);
        List<Guest> guests = GuestDAO.getAllGuests();
        for (Guest g : guests) {
            tableModel.addRow(new Object[]{
                    g.getGuestId(), g.getFirstName(), g.getLastName(), g.getPhone(), g.getEmail(), g.getNationality()
            });
        }
    }

    private void editSelectedGuest() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            int modelRow = table.convertRowIndexToModel(selectedRow);
            Guest guest = new Guest(
                    (int) tableModel.getValueAt(modelRow, 0),
                    (String) tableModel.getValueAt(modelRow, 1),
                    (String) tableModel.getValueAt(modelRow, 2),
                    (String) tableModel.getValueAt(modelRow, 3),
                    (String) tableModel.getValueAt(modelRow, 4),
                    null,
                    (String) tableModel.getValueAt(modelRow, 5),
                    null,
                    null
            );
            openGuestDialog(guest);
        } else {
            JOptionPane.showMessageDialog(this, "Please select a guest to edit.");
        }
    }

    private void deleteSelectedGuest() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            int modelRow = table.convertRowIndexToModel(selectedRow);
            int guestId = (int) tableModel.getValueAt(modelRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this guest?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (GuestDAO.deleteGuest(guestId)) {
                    loadGuests();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete guest.");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a guest to delete.");
        }
    }
}
