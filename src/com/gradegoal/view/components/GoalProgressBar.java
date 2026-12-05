package com.gradegoal.view.components;

import com.gradegoal.util.DisplayFormat;
import com.gradegoal.view.Theme;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Visual comparison of SGPA values on a 0–10 scale:
 * solid bar = current SGPA, faint bar = maximum achievable, cyan marker = desired SGPA.
 */
public class GoalProgressBar extends JComponent {

    private static final int PAD = 10;
    private static final int TRACK_Y = 30;
    private static final int TRACK_H = 14;

    private Double current;
    private Double desired;
    private Double maximum;

    public GoalProgressBar() {
        setPreferredSize(new Dimension(320, 80));
        setMinimumSize(new Dimension(200, 80));
        setToolTipText("Solid bar: current SGPA · faint bar: maximum achievable SGPA · marker: desired SGPA");
    }

    public void setValues(Double current, Double desired, Double maximum) {
        this.current = current;
        this.desired = desired;
        this.maximum = maximum;
        repaint();
    }

    private float xFor(double sgpa) {
        double clamped = Math.max(0, Math.min(10, sgpa));
        return (float) (PAD + (getWidth() - 2 * PAD) * clamped / 10.0);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        int left = PAD;
        int width = getWidth() - 2 * PAD;

        // Track
        g2.setColor(Theme.CARD_RAISED);
        g2.fill(new RoundRectangle2D.Float(left, TRACK_Y, width, TRACK_H, TRACK_H, TRACK_H));

        // Maximum achievable (faint)
        if (maximum != null) {
            g2.setColor(Theme.withAlpha(Theme.ACCENT, 55));
            float w = Math.max(TRACK_H, xFor(maximum) - left);
            g2.fill(new RoundRectangle2D.Float(left, TRACK_Y, w, TRACK_H, TRACK_H, TRACK_H));
        }

        // Current SGPA (solid gradient)
        if (current != null) {
            float end = xFor(current);
            float w = Math.max(TRACK_H, end - left);
            g2.setPaint(new GradientPaint(left, 0, Theme.ACCENT, left + width, 0, Theme.PURPLE));
            g2.fill(new RoundRectangle2D.Float(left, TRACK_Y, w, TRACK_H, TRACK_H, TRACK_H));
        }

        // Scale
        g2.setFont(Theme.font(Font.PLAIN, 11));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Theme.TEXT_DIM);
        for (int i = 0; i <= 10; i += 2) {
            String label = String.valueOf(i);
            float x = xFor(i);
            g2.drawString(label, x - fm.stringWidth(label) / 2f, TRACK_Y + TRACK_H + 18);
        }

        // Desired marker
        if (desired != null) {
            float x = xFor(desired);
            g2.setColor(Theme.CYAN);
            g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Line2D.Float(x, TRACK_Y - 6, x, TRACK_Y + TRACK_H + 4));
            g2.fill(new Ellipse2D.Float(x - 4, TRACK_Y - 10, 8, 8));
            g2.setFont(Theme.font(Font.BOLD, 12));
            fm = g2.getFontMetrics();
            String label = "Target " + DisplayFormat.sgpa(desired);
            float lx = Math.max(0, Math.min(getWidth() - fm.stringWidth(label), x - fm.stringWidth(label) / 2f));
            g2.drawString(label, lx, TRACK_Y - 14);
        } else {
            g2.setFont(Theme.font(Font.PLAIN, 12));
            g2.setColor(Theme.TEXT_DIM);
            g2.drawString("No desired SGPA set", left, TRACK_Y - 12);
        }

        // Current value label (top left when no target label would collide)
        if (current != null) {
            g2.setFont(Theme.font(Font.BOLD, 11));
            fm = g2.getFontMetrics();
            String label = DisplayFormat.sgpa(current);
            float end = xFor(current);
            if (end - left > fm.stringWidth(label) + 14) {
                g2.setColor(Color.WHITE);
                g2.drawString(label, end - fm.stringWidth(label) - 8,
                        TRACK_Y + (TRACK_H + fm.getAscent() - fm.getDescent()) / 2f);
            }
        }
        g2.dispose();
    }
}
