package com.gradegoal.view.components;

import com.gradegoal.view.Theme;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/** The Grade Goal logo: a target with a rising check mark on a blue–purple tile. */
public class AppLogo extends JComponent {

    private final int size;

    public AppLogo(int size) {
        this.size = size;
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
    }

    /** Window/taskbar icon image. */
    public static Image createImage(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        paintLogo(g2, size);
        g2.dispose();
        return image;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        paintLogo(g2, size);
        g2.dispose();
    }

    private static void paintLogo(Graphics2D g2, int s) {
        Theme.antialias(g2);
        g2.setPaint(new GradientPaint(0, 0, Theme.ACCENT, s, s, Theme.PURPLE));
        g2.fill(new RoundRectangle2D.Float(0, 0, s, s, s * 0.32f, s * 0.32f));

        float c = s / 2f;
        g2.setColor(new Color(255, 255, 255, 90));
        g2.setStroke(new BasicStroke(s * 0.06f));
        g2.draw(new Ellipse2D.Float(c - s * 0.30f, c - s * 0.30f, s * 0.60f, s * 0.60f));
        g2.setColor(new Color(255, 255, 255, 150));
        g2.draw(new Ellipse2D.Float(c - s * 0.16f, c - s * 0.16f, s * 0.32f, s * 0.32f));

        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(s * 0.085f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D check = new Path2D.Float();
        check.moveTo(s * 0.30, s * 0.52);
        check.lineTo(s * 0.45, s * 0.66);
        check.lineTo(s * 0.74, s * 0.32);
        g2.draw(check);
    }
}
