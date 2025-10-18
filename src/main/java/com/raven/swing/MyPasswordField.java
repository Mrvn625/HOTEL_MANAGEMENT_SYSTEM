package com.raven.swing;

import javax.swing.*;
import java.awt.*;

public class MyPasswordField extends JPasswordField {
    private String hint = "";

    public MyPasswordField() {
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
    }

    public void setHint(String hint) {
        this.hint = hint;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getPassword().length == 0 && !(hint == null || hint.isEmpty())) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.GRAY);
            g2.setFont(getFont().deriveFont(Font.ITALIC));
            g2.drawString(hint, 10, getHeight() / 2 + getFont().getSize() / 2 - 2);
            g2.dispose();
        }

    }
}
