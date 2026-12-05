package com.gradegoal.view.components;

import com.gradegoal.view.Theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.RoundRectangle2D;

/** Slim rounded scroll bar without arrow buttons. */
public class ModernScrollBarUI extends BasicScrollBarUI {

    private final Color track;

    public ModernScrollBarUI(Color track) {
        this.track = track;
    }

    /** Styles both scroll bars of a scroll pane and removes its border. */
    public static void apply(JScrollPane scrollPane, Color background) {
        if (scrollPane.getVerticalScrollBar() != null) {
            scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI(background));
            scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
            scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        }
        if (scrollPane.getHorizontalScrollBar() != null) {
            scrollPane.getHorizontalScrollBar().setUI(new ModernScrollBarUI(background));
            scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
            scrollPane.getHorizontalScrollBar().setUnitIncrement(18);
        }
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setViewportBorder(null);
        scrollPane.getViewport().setBackground(background);
        scrollPane.setBackground(background);
        JComponent corner = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(background);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        scrollPane.setCorner(JScrollPane.LOWER_RIGHT_CORNER, corner);
    }

    @Override
    protected void configureScrollBarColors() {
        thumbColor = new Color(0x34405F);
        trackColor = track;
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return emptyButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return emptyButton();
    }

    private static JButton emptyButton() {
        JButton button = new JButton();
        Dimension zero = new Dimension(0, 0);
        button.setPreferredSize(zero);
        button.setMinimumSize(zero);
        button.setMaximumSize(zero);
        return button;
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        g.setColor(track);
        g.fillRect(r.x, r.y, r.width, r.height);
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        g2.setColor(isThumbRollover() || isDragging ? new Color(0x4A5880) : thumbColor);
        g2.fill(new RoundRectangle2D.Float(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8));
        g2.dispose();
    }

    @Override
    protected Dimension getMinimumThumbSize() {
        return new Dimension(8, 40);
    }
}
