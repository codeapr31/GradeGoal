package com.gradegoal.view.components;

import com.gradegoal.view.Theme;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.geom.RoundRectangle2D;

/**
 * A panel with rounded corners, an optional outline and an optional gradient.
 * Base class for all "cards" in the interface (inheritance avoids repeating paint code).
 */
public class RoundedPanel extends JPanel {

    private int radius;
    private Color borderColor;
    private Color gradientEnd;

    public RoundedPanel(LayoutManager layout, Color background, int radius) {
        super(layout);
        this.radius = radius;
        setOpaque(false);
        setBackground(background);
    }

    /** Standard content card: dark surface, subtle outline, comfortable padding. */
    public static RoundedPanel card(LayoutManager layout) {
        RoundedPanel panel = new RoundedPanel(layout, Theme.CARD, 18);
        panel.setBorderColor(Theme.BORDER);
        panel.setBorder(new EmptyBorder(20, 22, 20, 22));
        return panel;
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public Color getBorderColor() {
        return borderColor;
    }

    /** When set, the background is painted as a diagonal gradient from background to this colour. */
    public void setGradientEnd(Color gradientEnd) {
        this.gradientEnd = gradientEnd;
        repaint();
    }

    public void setRadius(int radius) {
        this.radius = radius;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        int w = getWidth();
        int h = getHeight();
        if (gradientEnd != null) {
            g2.setPaint(new GradientPaint(0, 0, getBackground(), w, h, gradientEnd));
        } else {
            g2.setColor(getBackground());
        }
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, radius, radius));
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, radius, radius));
        }
        g2.dispose();
    }
}
