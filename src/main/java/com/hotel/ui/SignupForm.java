package com.hotel.ui;

import com.hotel.dao.StaffDAO;
import com.hotel.model.Staff;
import org.mindrot.jbcrypt.BCrypt;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class SignupForm extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmPassword;
    private JTextField txtFullName;
    private JComboBox<String> cmbRole;
    private JButton btnSignup;
    private JPanel titleBar;
    private Point mouseClickPoint;

    public SignupForm() {
        setUndecorated(true);
        setSize(500, 320);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        titleBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        titleBar.setBackground(new Color(45, 62, 250, 255));
        add(titleBar, BorderLayout.NORTH);

        JButton btnMin = new JButton("_");
        JButton btnMax = new JButton("⬜");
        JButton btnClose = new JButton("X");

        styleTitleBarButton(btnMin, new Color(45, 62, 250));
        styleTitleBarButton(btnMax, new Color(45, 62, 250));
        styleTitleBarButton(btnClose, new Color(200, 50, 50));

        btnMin.addActionListener(e -> setState(Frame.ICONIFIED));
        btnMax.addActionListener(e -> setExtendedState(
                getExtendedState() == Frame.MAXIMIZED_BOTH ? Frame.NORMAL : Frame.MAXIMIZED_BOTH));
        btnClose.addActionListener(e -> System.exit(0));

        titleBar.add(btnMin);
        titleBar.add(btnMax);
        titleBar.add(btnClose);

        // Enable dragging window
        titleBar.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                mouseClickPoint = e.getPoint();
            }
        });
        titleBar.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                Point currCoords = e.getLocationOnScreen();
                setLocation(currCoords.x - mouseClickPoint.x, currCoords.y - mouseClickPoint.y);
            }
        });
        // Background panel
        JPanel bgPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(48, 223, 9, 137);
                Color color2 = new Color(48, 223, 9, 137);
                int w = getWidth(), h = getHeight();
                g2d.setPaint(new GradientPaint(0, 0, color1, w, h, color2));
                g2d.fillRect(0, 0, w, h);
            }
        };
        bgPanel.setLayout(new GridBagLayout());
        add(bgPanel, BorderLayout.CENTER);

        // Form panel
        JPanel formPanel = new JPanel();
        formPanel.setBackground(new Color(144, 209, 144, 242));
        formPanel.setPreferredSize(new Dimension(350, 300));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formPanel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblUsername = new JLabel("Username:");
        styleLabel(lblUsername);
        formPanel.add(lblUsername, gbc);

        gbc.gridx = 1;
        txtUsername = new JTextField();
        styleTextField(txtUsername);
        formPanel.add(txtUsername, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblPassword = new JLabel("Password:");
        styleLabel(lblPassword);
        formPanel.add(lblPassword, gbc);

        gbc.gridx = 1;
        txtPassword = new JPasswordField();
        styleTextField(txtPassword);
        formPanel.add(txtPassword, gbc);

        // Confirm Password
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblConfirm = new JLabel("Confirm Password:");
        styleLabel(lblConfirm);
        formPanel.add(lblConfirm, gbc);

        gbc.gridx = 1;
        txtConfirmPassword = new JPasswordField();
        styleTextField(txtConfirmPassword);
        formPanel.add(txtConfirmPassword, gbc);

        // Full Name
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lblFullName = new JLabel("Full Name:");
        styleLabel(lblFullName);
        formPanel.add(lblFullName, gbc);

        gbc.gridx = 1;
        txtFullName = new JTextField();
        styleTextField(txtFullName);
        formPanel.add(txtFullName, gbc);

        // Role
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel lblRole = new JLabel("Role:");
        styleLabel(lblRole);
        formPanel.add(lblRole, gbc);

        gbc.gridx = 1;
        cmbRole = new JComboBox<>(new String[]{"Admin", "Manager", "Receptionist"});
        cmbRole.setBackground(Color.WHITE);
        cmbRole.setForeground(new Color(50, 50, 50));
        cmbRole.setFont(new Font("Inter", Font.PLAIN, 14));
        formPanel.add(cmbRole, gbc);

        // Signup button
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        btnSignup = new JButton("Signup");
        styleButton(btnSignup, new Color(45, 125, 250), Color.WHITE);
        formPanel.add(btnSignup, gbc);

        bgPanel.add(formPanel);

        btnSignup.addActionListener(e -> signupAction());

        setVisible(true);
    }

    private void styleTextField(JTextField field) {
        field.setPreferredSize(new Dimension(200, 30));
        field.setForeground(new Color(255, 255, 255));
        field.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 100), 2));
        field.setFont(new Font("Inter", Font.PLAIN, 14));
    }

    private void styleLabel(JLabel label) {
        label.setForeground(new Color(50, 50, 50));
        label.setFont(new Font("Inter", Font.PLAIN, 14));
    }

    private void styleButton(JButton button, Color bg, Color fg) {
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFont(new Font("Inter", Font.BOLD, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(MouseEvent e) { button.setBackground(bg.brighter()); }
            public void mouseExited(MouseEvent e) { button.setBackground(bg); }
        });
    }

    private void styleTitleBarButton(JButton button, Color bg) {
        button.setPreferredSize(new Dimension(45, 30));
        button.setBackground(bg);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Inter", Font.BOLD, 14));
        button.setBorder(null);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void signupAction() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String confirm = new String(txtConfirmPassword.getPassword());
        String fullName = txtFullName.getText().trim();
        String role = (String) cmbRole.getSelectedItem();

        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!");
            return;
        }
        Staff staff = new Staff(username, password, fullName, role);


        boolean created = StaffDAO.addStaff(staff);
        if (created) {
            JOptionPane.showMessageDialog(this, "Signup successful!");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Username already exists or error occurred!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SignupForm::new);
    }
}
