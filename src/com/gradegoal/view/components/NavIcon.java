package com.gradegoal.view.components;

import com.gradegoal.view.Theme;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Simple line icons drawn with Java 2D, so the app needs no image files.
 * The icon uses the foreground colour of the component it is painted on.
 */
public class NavIcon implements Icon {

    public enum Type { DASHBOARD, CALCULATOR, TARGET, INFO, SAVE, LOAD, PLUS, EDIT, TRASH, RESET, SAMPLE, CHECK }

    private final Type type;
    private final int size;
    private final Color color;

    public NavIcon(Type type, int size, Color color) {
        this.type = type;
        this.size = size;
        this.color = color;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        g2.translate(x, y);
        g2.scale(size / 18.0, size / 18.0);
        g2.setColor(color != null ? color : (c != null ? c.getForeground() : Theme.TEXT));
        g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (type) {
            case DASHBOARD -> {
                g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, 6.5f, 6.5f, 2.5f, 2.5f));
                g2.draw(new RoundRectangle2D.Float(10f, 1.5f, 6.5f, 6.5f, 2.5f, 2.5f));
                g2.draw(new RoundRectangle2D.Float(1.5f, 10f, 6.5f, 6.5f, 2.5f, 2.5f));
                g2.draw(new RoundRectangle2D.Float(10f, 10f, 6.5f, 6.5f, 2.5f, 2.5f));
            }
            case CALCULATOR -> {
                g2.draw(new RoundRectangle2D.Float(3f, 1.5f, 12f, 15f, 3f, 3f));
                g2.draw(new Line2D.Float(6f, 5.5f, 12f, 5.5f));
                for (int row = 0; row < 2; row++) {
                    for (int col = 0; col < 3; col++) {
                        g2.fill(new Ellipse2D.Float(5.6f + col * 3f, 9f + row * 3.6f, 1.8f, 1.8f));
                    }
                }
            }
            case TARGET -> {
                g2.draw(new Ellipse2D.Float(1.5f, 1.5f, 15f, 15f));
                g2.draw(new Ellipse2D.Float(5f, 5f, 8f, 8f));
                g2.fill(new Ellipse2D.Float(7.6f, 7.6f, 2.8f, 2.8f));
            }
            case INFO -> {
                g2.draw(new Ellipse2D.Float(1.5f, 1.5f, 15f, 15f));
                g2.draw(new Line2D.Float(9f, 8.2f, 9f, 12.8f));
                g2.fill(new Ellipse2D.Float(8f, 4.6f, 2f, 2f));
            }
            case SAVE -> {
                Path2D p = new Path2D.Float();
                p.moveTo(2.5, 2.5);
                p.lineTo(12.5, 2.5);
                p.lineTo(15.5, 5.5);
                p.lineTo(15.5, 15.5);
                p.lineTo(2.5, 15.5);
                p.closePath();
                g2.draw(p);
                g2.draw(new Line2D.Float(5.5f, 2.5f, 5.5f, 6.5f));
                g2.draw(new Line2D.Float(5.5f, 6.5f, 11f, 6.5f));
                g2.draw(new RoundRectangle2D.Float(5.5f, 10f, 7f, 5.5f, 1.5f, 1.5f));
            }
            case LOAD -> {
                Path2D p = new Path2D.Float();
                p.moveTo(1.8, 4);
                p.lineTo(7, 4);
                p.lineTo(8.8, 6);
                p.lineTo(16.2, 6);
                p.lineTo(16.2, 15);
                p.lineTo(1.8, 15);
                p.closePath();
                g2.draw(p);
            }
            case PLUS -> {
                g2.draw(new Line2D.Float(9f, 3f, 9f, 15f));
                g2.draw(new Line2D.Float(3f, 9f, 15f, 9f));
            }
            case EDIT -> {
                Path2D p = new Path2D.Float();
                p.moveTo(3, 15);
                p.lineTo(3.6, 11.6);
                p.lineTo(12, 3.2);
                p.lineTo(14.8, 6);
                p.lineTo(6.4, 14.4);
                p.closePath();
                g2.draw(p);
            }
            case TRASH -> {
                g2.draw(new Line2D.Float(2.5f, 4.5f, 15.5f, 4.5f));
                g2.draw(new Line2D.Float(7f, 2f, 11f, 2f));
                Path2D p = new Path2D.Float();
                p.moveTo(4, 4.5);
                p.lineTo(5, 16);
                p.lineTo(13, 16);
                p.lineTo(14, 4.5);
                g2.draw(p);
            }
            case RESET -> {
                g2.draw(new Arc2D.Float(2.5f, 2.5f, 13f, 13f, 110, 290, Arc2D.OPEN));
                Path2D p = new Path2D.Float();
                p.moveTo(2.5, 2.2);
                p.lineTo(6.2, 3.8);
                p.lineTo(3.6, 7);
                g2.draw(p);
            }
            case SAMPLE -> {
                g2.draw(new RoundRectangle2D.Float(3f, 1.5f, 12f, 15f, 3f, 3f));
                g2.draw(new Line2D.Float(6f, 6f, 12f, 6f));
                g2.draw(new Line2D.Float(6f, 9f, 12f, 9f));
                g2.draw(new Line2D.Float(6f, 12f, 10f, 12f));
            }
            case CHECK -> {
                Path2D p = new Path2D.Float();
                p.moveTo(3, 9.5);
                p.lineTo(7, 13.5);
                p.lineTo(15, 4.5);
                g2.draw(p);
            }
        }
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }
}
