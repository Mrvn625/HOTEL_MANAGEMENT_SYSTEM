package com.hotel.ui;

import com.hotel.dao.StaffDAO;
import com.hotel.model.Staff;
import com.raven.swing.PanelRound;
import com.raven.swing.MyTextField;
import com.raven.swing.MyPasswordField;
import com.raven.swing.Button;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginForm extends JFrame {
    private MyTextField txtUsername;
    private MyPasswordField txtPassword;
    private Button btnLogin, btnSignup;
    private JPanel titleBar;
    private Point mouseClickPoint;

    // ====== COLOR CONFIGURATION ======
    private final Color colorTitleBar = new Color(45, 62, 250);
    private final Color colorTitleBarText = Color.WHITE;
    private final Color colorCloseButton = new Color(200, 50, 50);

    private final Color colorGradientTop = new Color(86, 213, 86, 137);
    private final Color colorGradientBottom = new Color(207, 115, 195);

    private final Color colorFormBackground = new Color(181, 151, 151);
    private final Color colorLabel = new Color(0, 0, 0, 236);
    private final Color colorLabelTitle = new Color(45, 45, 45);

    private final Color colorTextFieldForeground = new Color(0, 0, 0, 236);
    private final Color colorTextFieldBorder = new Color(100, 100, 100);
    private final Color colorTextFieldFocusBorder = new Color(45, 125, 250);

    private final Color colorButtonPrimary = new Color(45, 125, 250);
    private final Color colorButtonText = Color.WHITE;

    public LoginForm() {
        setUndecorated(true);
        setSize(500, 320);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ===== TITLE BAR =====
        titleBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        titleBar.setBackground(colorTitleBar);
        add(titleBar, BorderLayout.NORTH);

        JButton btnMin = new JButton("_");
        JButton btnMax = new JButton("⬜");
        JButton btnClose = new JButton("X");

        styleTitleBarButton(btnMin, colorTitleBar);
        styleTitleBarButton(btnMax, colorTitleBar);
        styleTitleBarButton(btnClose, colorCloseButton);

        btnMin.addActionListener(e -> setState(Frame.ICONIFIED));
        btnMax.addActionListener(e -> setExtendedState(
                getExtendedState() == Frame.MAXIMIZED_BOTH ? Frame.NORMAL : Frame.MAXIMIZED_BOTH));
        btnClose.addActionListener(e -> System.exit(0));

        titleBar.add(btnMin);
        titleBar.add(btnMax);
        titleBar.add(btnClose);

        // Drag window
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

        // ===== BACKGROUND PANEL WITH GRADIENT =====
        JPanel bgPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                int w = getWidth();
                int h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, colorGradientTop, w, h, colorGradientBottom);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        bgPanel.setLayout(new GridBagLayout());
        add(bgPanel, BorderLayout.CENTER);
        // ===== FORM CARD =====
        PanelRound formPanel = new PanelRound();
        formPanel.setBackground(colorFormBackground);
        formPanel.setPreferredSize(new Dimension(340, 220));
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("Hotel Management Login", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Inter", Font.BOLD, 16));
        lblTitle.setForeground(colorLabelTitle);
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(lblTitle, gbc);

        // ===== USERNAME =====
        gbc.gridy++;
        gbc.gridwidth = 1;
        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setFont(new Font("Inter", Font.PLAIN, 16));
        lblUsername.setForeground(colorLabel);
        formPanel.add(lblUsername, gbc);

        txtUsername = new MyTextField();
        txtUsername.setHint("Enter username");
        txtUsername.setFont(new Font("Inter", Font.PLAIN, 14));
        txtUsername.setForeground(colorTextFieldForeground);
        txtUsername.setBorder(BorderFactory.createLineBorder(colorTextFieldBorder, 1));
        addFocusEffect(txtUsername);
        gbc.gridx = 1;
        formPanel.add(txtUsername, gbc);

        // ===== PASSWORD =====
        gbc.gridx = 0;
        gbc.gridy++;
        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setFont(new Font("Inter", Font.PLAIN, 14));
        lblPassword.setForeground(colorLabel);
        formPanel.add(lblPassword, gbc);

        txtPassword = new MyPasswordField();
        txtPassword.setHint("Enter password");
        txtPassword.setFont(new Font("Inter", Font.PLAIN, 14));
        txtPassword.setForeground(colorTextFieldForeground);
        txtPassword.setBorder(BorderFactory.createLineBorder(colorTextFieldBorder, 1));
        addFocusEffect(txtPassword);
        gbc.gridx = 1;
        formPanel.add(txtPassword, gbc);

        // ===== BUTTONS =====
        gbc.gridx = 0;
        gbc.gridy++;
        btnLogin = new Button();
        btnLogin.setBackground(colorButtonPrimary);
        btnLogin.setForeground(colorButtonText);
        btnLogin.setText("Login");
        btnLogin.setPreferredSize(new Dimension(120, 35));
        formPanel.add(btnLogin, gbc);

        gbc.gridx = 1;
        btnSignup = new Button();
        btnSignup.setBackground(colorButtonPrimary);
        btnSignup.setForeground(colorButtonText);
        btnSignup.setText("Signup");
        btnSignup.setPreferredSize(new Dimension(120, 35));
        formPanel.add(btnSignup, gbc);

        bgPanel.add(formPanel);

        // ===== ACTIONS =====
        btnLogin.addActionListener(e -> loginAction());
        btnSignup.addActionListener(e -> new SignupForm());

        btnSignup.setVisible(true);
    }

    private void addFocusEffect(JComponent field) {
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createLineBorder(colorTextFieldFocusBorder, 2));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createLineBorder(colorTextFieldBorder, 1));
            }
        });
    }

    private void styleTitleBarButton(JButton button, Color bg) {
        button.setPreferredSize(new Dimension(45, 30));
        button.setBackground(bg);
        button.setForeground(colorTitleBarText);
        button.setFocusPainted(false);
        button.setFont(new Font("Inter", Font.BOLD, 14));
        button.setBorder(null);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c.getBackground());
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 12, 12);
                super.paint(g2, c);
                g2.dispose();
            }
        });

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bg.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bg);
            }
        });
    }

    private void loginAction() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password!");
            return;
        }

        Staff staff = StaffDAO.authenticate(username, password);
        if (staff != null) {
            JOptionPane.showMessageDialog(this, "Login successful! Welcome " + staff.getFullName());
            dispose();
            new Dashboard(staff);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginForm::new);
    }
}
