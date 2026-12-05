package com.gradegoal.view.components;

import com.gradegoal.view.Theme;

import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/** Sidebar navigation item. Selected items get a gradient highlight and an accent bar. */
public class NavButton extends JToggleButton {

    private boolean hover;

    public NavButton(String text, NavIcon.Type iconType) {
        super(text);
        setIcon(new NavIcon(iconType, 18, null));
        setIconTextGap(12);
        setHorizontalAlignment(SwingConstants.LEFT);
        setFont(Theme.font(Font.BOLD, 14));
        setForeground(Theme.TEXT_MUTED);
        setBorder(new EmptyBorder(11, 16, 11, 16));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        setAlignmentX(LEFT_ALIGNMENT);
        addItemListener(e -> setForeground(isSelected() ? Theme.TEXT : Theme.TEXT_MUTED));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        int w = getWidth();
        int h = getHeight();
        if (isSelected()) {
            g2.setPaint(new GradientPaint(0, 0, Theme.withAlpha(Theme.ACCENT, 80), w, 0,
                    Theme.withAlpha(Theme.PURPLE, 25)));
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 12, 12));
            g2.setColor(Theme.ACCENT);
            g2.fill(new RoundRectangle2D.Float(0, 10, 3.5f, h - 20, 3, 3));
        } else if (hover) {
            g2.setColor(new Color(0x151C30));
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 12, 12));
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
