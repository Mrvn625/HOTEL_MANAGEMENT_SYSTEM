package com.hotel.ui;

import com.hotel.model.Staff;
import com.hotel.ui.RoomCardsPanel;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Dashboard extends JFrame {
    private JTabbedPane tabs;
    private JPanel sidebar;

    public Dashboard(Staff staff) {
        setTitle("Hotel Management Dashboard - " + staff.getRole());
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Sidebar
        sidebar = new JPanel();
        sidebar.setBackground(new Color(34, 34, 34));
        sidebar.setLayout(new GridLayout(0, 1, 0, 10));
        sidebar.setPreferredSize(new Dimension(180, getHeight()));

        addSidebarButton("Rooms", () -> tabs.setSelectedIndex(0));
        addSidebarButton("Guests", () -> tabs.setSelectedIndex(1));
        addSidebarButton("Bookings", () -> tabs.setSelectedIndex(2));
        addSidebarButton("Payments", () -> tabs.setSelectedIndex(3));
        if (staff.getRole().equals("Admin")) {
            addSidebarButton("Staff", () -> tabs.setSelectedIndex(4));
        }
        addSidebarButton("Logout", () -> {
            dispose();
            new LoginForm();
        });

        add(sidebar, BorderLayout.WEST);

        // Tabbed content
        tabs = new JTabbedPane();
        tabs.setFont(new Font("Inter", Font.PLAIN, 14));
        tabs.setUI(new CustomTabbedPaneUI()); // sleek tab UI

        // Add module panels
        tabs.add("Rooms", new RoomCardsPanel());
        tabs.add("Guests", new GuestFormPanel());
        tabs.add("Bookings", new BookingFormPanel(new RoomCardsPanel()));
        tabs.add("Payments", new PaymentPanel());
        if (staff.getRole().equals("Admin")) {
            tabs.add("Staff", new StaffManagementPanel());
        }

        add(tabs, BorderLayout.CENTER);

        // Top bar
        JPanel topBar = new JPanel();
        topBar.setBackground(new Color(12, 12, 12));
        topBar.setLayout(new BorderLayout());
        JLabel lblTitle = new JLabel("Hotel Management Dashboard", SwingConstants.LEFT);
        lblTitle.setFont(new Font("Inter", Font.BOLD, 20));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 5));
        topBar.add(lblTitle, BorderLayout.WEST);
        JLabel lblRole = new JLabel(staff.getRole(), SwingConstants.RIGHT);
        lblRole.setFont(new Font("Inter", Font.PLAIN, 14));
        lblRole.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 15));
        topBar.add(lblRole, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        getContentPane().setBackground(new Color(240, 240, 240));
        setVisible(true);
    }

    private void addSidebarButton(String text, Runnable action) {
        JLabel btn = new JLabel(text, SwingConstants.CENTER);
        btn.setFont(new Font("Inter", Font.BOLD, 14));
        btn.setOpaque(true);
        btn.setBackground(new Color(34, 34, 34));
        btn.setForeground(Color.WHITE);
        btn.setBorder(new LineBorder(new Color(45, 125, 250), 1, true));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(45, 125, 250));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(34, 34, 34));
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }
        });
        sidebar.add(btn);
    }

    // Optional: Custom tab UI for cleaner look
    private static class CustomTabbedPaneUI extends javax.swing.plaf.basic.BasicTabbedPaneUI {
        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabAreaInsets.left = 10;
        }

        @Override
        protected void paintTabBackground(Graphics g, int tabPlacement,
                                          int tabIndex, int x, int y, int w, int h, boolean isSelected) {
            Graphics2D g2 = (Graphics2D) g;
            if (isSelected) g2.setColor(new Color(45, 125, 250));
            else g2.setColor(new Color(200, 200, 200));
            g2.fillRoundRect(x, y, w, h, 10, 10);
        }

        @Override
        protected void paintText(Graphics g, int tabPlacement, Font font, java.awt.FontMetrics metrics,
                                 int tabIndex, String title, java.awt.Rectangle textRect, boolean isSelected) {
            g.setFont(new Font("Inter", Font.BOLD, 14));
            g.setColor(isSelected ? Color.WHITE : Color.BLACK);
            g.drawString(title, textRect.x, textRect.y + metrics.getAscent());
        }
    }
}
