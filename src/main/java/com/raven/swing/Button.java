package com.raven.swing;

import javax.swing.*;
import java.awt.*;

public class Button extends JButton {
    public Button() {
        setFocusPainted(false);
        setBorderPainted(false);
        setForeground(Color.WHITE);
        setBackground(new Color(70, 130, 180));
        setFont(new Font("Inter", Font.BOLD, 14));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
        super.paintComponent(g);
        g2.dispose();

    }
}
