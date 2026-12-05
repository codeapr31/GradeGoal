package com.gradegoal.view.components;

import com.gradegoal.view.Theme;

import javax.swing.JToggleButton;
import javax.swing.border.EmptyBorder;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;

/** One option of a segmented (pill-style) switch. */
public class SegmentButton extends JToggleButton {

    public SegmentButton(String text, NavIcon.Type icon) {
        super(text);
        if (icon != null) {
            setIcon(new NavIcon(icon, 16, null));
            setIconTextGap(8);
        }
        setFont(Theme.font(Font.BOLD, 13.5f));
        setForeground(Theme.TEXT_MUTED);
        setBorder(new EmptyBorder(9, 18, 9, 18));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addItemListener(e -> setForeground(isSelected() ? java.awt.Color.WHITE : Theme.TEXT_MUTED));
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (isSelected()) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            g2.setPaint(new GradientPaint(0, 0, Theme.ACCENT, getWidth(), getHeight(), Theme.PURPLE));
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
