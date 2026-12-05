package com.gradegoal.view;

import com.gradegoal.model.Grade;
import com.gradegoal.model.Subject;
import com.gradegoal.service.GradeCalculator;
import com.gradegoal.util.DisplayFormat;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Bar chart of each subject's final total (out of 100), with the grade boundaries drawn as
 * guide lines. Subjects with missing marks are shown as an empty outline.
 */
public class ChartPanel extends JComponent {

    private static final int[] GUIDES = {50, 55, 60, 70, 80, 90};

    private record Bar(String name, Double actual, Integer rounded, Grade grade) {
    }

    private final List<Bar> bars = new ArrayList<>();
    private final List<java.awt.Rectangle> hitAreas = new ArrayList<>();

    public ChartPanel() {
        setPreferredSize(new Dimension(520, 290));
        setMinimumSize(new Dimension(300, 240));
        setToolTipText("");
    }

    public void setSubjects(List<Subject> subjects) {
        bars.clear();
        for (Subject s : subjects) {
            bars.add(new Bar(s.getName(), GradeCalculator.actualFinalTotal(s),
                    GradeCalculator.roundedFinalTotal(s), GradeCalculator.grade(s)));
        }
        repaint();
    }

    @Override
    public String getToolTipText(MouseEvent event) {
        for (int i = 0; i < hitAreas.size() && i < bars.size(); i++) {
            if (hitAreas.get(i).contains(event.getPoint())) {
                Bar bar = bars.get(i);
                if (bar.actual() == null) {
                    return bar.name() + ": marks incomplete";
                }
                return bar.name() + ": " + DisplayFormat.marks(bar.actual()) + " → " + bar.rounded()
                        + " (" + bar.grade().getLabel() + ", " + bar.grade().getGradePoint() + " GP)";
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        hitAreas.clear();

        int left = 38;
        int right = 30;
        int top = 26;
        int bottom = 34;
        int plotW = getWidth() - left - right;
        int plotH = getHeight() - top - bottom;
        if (plotW < 50 || plotH < 50) {
            g2.dispose();
            return;
        }

        // Axis labels and grade guide lines
        g2.setFont(Theme.font(Font.PLAIN, 11));
        FontMetrics fm = g2.getFontMetrics();
        for (int v = 0; v <= 100; v += 25) {
            int y = top + plotH - plotH * v / 100;
            g2.setColor(Theme.withAlpha(Theme.BORDER, 160));
            g2.draw(new Line2D.Float(left, y, left + plotW, y));
            g2.setColor(Theme.TEXT_DIM);
            String label = String.valueOf(v);
            g2.drawString(label, left - 8 - fm.stringWidth(label), y + 4);
        }
        float[] dash = {4f, 4f};
        for (int guide : GUIDES) {
            int y = top + plotH - plotH * guide / 100;
            Grade grade = Grade.fromRoundedMarks(guide);
            g2.setColor(Theme.withAlpha(Theme.gradeColor(grade), 70));
            g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, dash, 0));
            g2.draw(new Line2D.Float(left, y, left + plotW, y));
            g2.setColor(Theme.withAlpha(Theme.gradeColor(grade), 200));
            g2.drawString(grade.getLabel(), left + plotW + 6, y + 4);
        }
        g2.setStroke(new BasicStroke(1f));

        if (bars.isEmpty()) {
            g2.setFont(Theme.font(Font.PLAIN, 14));
            g2.setColor(Theme.TEXT_MUTED);
            String msg = "Add subjects to see your performance chart";
            fm = g2.getFontMetrics();
            g2.drawString(msg, left + (plotW - fm.stringWidth(msg)) / 2, top + plotH / 2);
            g2.dispose();
            return;
        }

        int count = bars.size();
        float slot = plotW / (float) count;
        float barW = Math.min(56, slot * 0.58f);
        for (int i = 0; i < count; i++) {
            Bar bar = bars.get(i);
            float x = left + slot * i + (slot - barW) / 2;
            int baseY = top + plotH;
            hitAreas.add(new java.awt.Rectangle((int) (left + slot * i), top, (int) slot, plotH + bottom));

            if (bar.actual() == null) {
                g2.setColor(Theme.withAlpha(Theme.TEXT_DIM, 120));
                g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, dash, 0));
                g2.draw(new RoundRectangle2D.Float(x, top + plotH * 0.55f, barW, plotH * 0.45f, 8, 8));
                g2.setStroke(new BasicStroke(1f));
                g2.setFont(Theme.font(Font.BOLD, 12));
                fm = g2.getFontMetrics();
                g2.drawString("?", x + (barW - fm.stringWidth("?")) / 2, top + plotH * 0.55f - 6);
            } else {
                float h = (float) (plotH * Math.min(100, bar.actual()) / 100.0);
                Color c = Theme.gradeColor(bar.grade());
                g2.setPaint(new GradientPaint(0, baseY - h, c, 0, baseY, Theme.withAlpha(c, 90)));
                g2.fill(new RoundRectangle2D.Float(x, baseY - h, barW, h, 8, 8));
                g2.setFont(Theme.font(Font.BOLD, 12));
                fm = g2.getFontMetrics();
                String label = bar.rounded() + " · " + bar.grade().getLabel();
                g2.setColor(Theme.TEXT);
                g2.drawString(label, x + (barW - fm.stringWidth(label)) / 2, baseY - h - 6);
            }

            // Subject name (shortened to fit)
            g2.setFont(Theme.font(Font.PLAIN, 11.5f));
            fm = g2.getFontMetrics();
            String name = shorten(bar.name(), fm, (int) slot - 6);
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString(name, left + slot * i + (slot - fm.stringWidth(name)) / 2, baseY + 20);
        }
        g2.dispose();
    }

    private static String shorten(String text, FontMetrics fm, int maxWidth) {
        if (fm.stringWidth(text) <= maxWidth) {
            return text;
        }
        String ellipsis = "…";
        for (int end = text.length() - 1; end > 0; end--) {
            String candidate = text.substring(0, end).trim() + ellipsis;
            if (fm.stringWidth(candidate) <= maxWidth) {
                return candidate;
            }
        }
        return ellipsis;
    }
}
