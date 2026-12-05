package com.gradegoal.view.components;

import com.gradegoal.view.Theme;

import javax.swing.AbstractButton;
import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** Rounded, modern check box icon (used by every JCheckBox, including table cells). */
public class CheckIcon implements Icon {

    private static final int SIZE = 18;

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        boolean selected = c instanceof AbstractButton button && button.isSelected();
        boolean enabled = c == null || c.isEnabled();
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        RoundRectangle2D box = new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, SIZE - 1, SIZE - 1, 6, 6);
        if (selected) {
            g2.setColor(enabled ? Theme.ACCENT : Theme.TEXT_DIM);
            g2.fill(box);
            g2.setColor(java.awt.Color.WHITE);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D tick = new Path2D.Float();
            tick.moveTo(x + 4.5, y + 9.5);
            tick.lineTo(x + 7.8, y + 12.8);
            tick.lineTo(x + 13.5, y + 5.8);
            g2.draw(tick);
        } else {
            g2.setColor(Theme.INPUT);
            g2.fill(box);
            g2.setColor(Theme.TEXT_DIM);
            g2.setStroke(new BasicStroke(1.4f));
            g2.draw(box);
        }
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return SIZE;
    }

    @Override
    public int getIconHeight() {
        return SIZE;
    }
}
