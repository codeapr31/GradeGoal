package com.gradegoal.view.components;

import com.gradegoal.model.GoalStatus;
import com.gradegoal.view.Theme;

import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/** Coloured pill that shows a goal status ("Target achievable", ...). */
public class StatusBadge extends JLabel {

    private Color color = Theme.TEXT_MUTED;

    public StatusBadge() {
        setFont(Theme.font(Font.BOLD, 13));
        setBorder(new EmptyBorder(6, 28, 6, 14));
        setOpaque(false);
        setStatus(null);
    }

    public void setStatus(GoalStatus status) {
        setStatus(status, status == null ? "No target set" : status.getLabel());
    }

    public void setStatus(GoalStatus status, String text) {
        color = Theme.statusColor(status);
        setText(text);
        setForeground(color);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        int h = getHeight();
        RoundRectangle2D pill = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, h - 1f, h, h);
        g2.setColor(Theme.withAlpha(color, 34));
        g2.fill(pill);
        g2.setColor(Theme.withAlpha(color, 110));
        g2.draw(pill);
        g2.setColor(color);
        g2.fill(new Ellipse2D.Float(12, h / 2f - 4, 8, 8));
        g2.dispose();
        super.paintComponent(g);
    }
}
