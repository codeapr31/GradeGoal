package com.gradegoal.view.components;

import com.gradegoal.view.Theme;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/** Rounded button in four styles. Painting is custom so it looks the same on every OS. */
public class ModernButton extends JButton {

    public enum Variant { PRIMARY, SECONDARY, DANGER, GHOST }

    private final Variant variant;
    private boolean hover;

    public ModernButton(String text, Variant variant) {
        this(text, variant, null);
    }

    public ModernButton(String text, Variant variant, NavIcon.Type icon) {
        super(text);
        this.variant = variant;
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setFont(Theme.font(Font.BOLD, 13.5f));
        setBorder(new EmptyBorder(9, 18, 9, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setForeground(switch (variant) {
            case PRIMARY -> Color.WHITE;
            case DANGER -> Theme.DANGER;
            default -> Theme.TEXT;
        });
        if (icon != null) {
            setIcon(new NavIcon(icon, 16, null));
            setIconTextGap(8);
        }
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
        RoundRectangle2D shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, 12, 12);
        boolean pressed = getModel().isPressed();
        boolean enabled = isEnabled();

        switch (variant) {
            case PRIMARY -> {
                Color start = pressed ? Theme.ACCENT.darker() : hover ? brighter(Theme.ACCENT) : Theme.ACCENT;
                Color end = pressed ? Theme.PURPLE.darker() : hover ? brighter(Theme.PURPLE) : Theme.PURPLE;
                if (!enabled) {
                    start = Theme.CARD_RAISED;
                    end = Theme.CARD_RAISED;
                }
                g2.setPaint(new GradientPaint(0, 0, start, w, h, end));
                g2.fill(shape);
            }
            case SECONDARY -> {
                g2.setColor(pressed ? Theme.SELECTION : hover ? new Color(0x26304F) : Theme.CARD_RAISED);
                g2.fill(shape);
                g2.setColor(hover ? Theme.ACCENT : Theme.BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
            }
            case DANGER -> {
                g2.setColor(Theme.withAlpha(Theme.DANGER, pressed ? 70 : hover ? 45 : 22));
                g2.fill(shape);
                g2.setColor(Theme.withAlpha(Theme.DANGER, hover ? 200 : 110));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
            }
            case GHOST -> {
                if (hover || pressed) {
                    g2.setColor(pressed ? Theme.SELECTION : Theme.CARD_RAISED);
                    g2.fill(shape);
                }
            }
        }
        g2.dispose();
        super.paintComponent(g);
    }

    private static Color brighter(Color c) {
        return new Color(Math.min(255, c.getRed() + 22), Math.min(255, c.getGreen() + 22), Math.min(255, c.getBlue() + 22));
    }
}
