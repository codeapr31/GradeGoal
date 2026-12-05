package com.gradegoal.view.components;

import com.gradegoal.view.Theme;

import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 * A metric card: small caption, large value, subtitle line.
 * Extends RoundedPanel (inheritance) and adds the label layout on top.
 */
public class StatCard extends RoundedPanel {

    private final JLabel titleLabel;
    private final JLabel valueLabel;
    private final JLabel subtitleLabel;

    public StatCard(String title, String tooltip, Color accent, boolean compact) {
        super(new BorderLayout(0, compact ? 4 : 6), Theme.CARD, 18);
        setBorderColor(Theme.BORDER);
        setBorder(compact ? new EmptyBorder(14, 16, 14, 16) : new EmptyBorder(18, 20, 18, 20));

        titleLabel = UiFactory.caption(title.toUpperCase());
        titleLabel.setIcon(new DotIcon(accent));
        titleLabel.setIconTextGap(8);
        valueLabel = new JLabel("—");
        valueLabel.setFont(Theme.font(Font.BOLD, compact ? 22 : 30));
        valueLabel.setForeground(Theme.TEXT);
        subtitleLabel = UiFactory.muted(" ", 12.5f);

        add(titleLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
        add(subtitleLabel, BorderLayout.SOUTH);

        if (tooltip != null) {
            setToolTipText(tooltip);
            titleLabel.setToolTipText(tooltip);
            valueLabel.setToolTipText(tooltip);
            subtitleLabel.setToolTipText(tooltip);
        }
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    public void setValueColor(Color color) {
        valueLabel.setForeground(color);
    }

    public void setSubtitle(String subtitle) {
        subtitleLabel.setText(subtitle == null || subtitle.isEmpty() ? " " : subtitle);
    }

    /** Highlighted cards use the blue → purple gradient (used for the SGPA result). */
    public void setHighlighted(boolean highlighted) {
        if (highlighted) {
            setBackground(new Color(0x3D5BD9));
            setGradientEnd(new Color(0x7A3FE0));
            setBorderColor(null);
            titleLabel.setForeground(new Color(0xDCE3FF));
            subtitleLabel.setForeground(new Color(0xDCE3FF));
            valueLabel.setForeground(Color.WHITE);
            valueLabel.setFont(Theme.font(Font.BOLD, 40));
        }
    }

    /** Small coloured dot in front of the caption. */
    private static final class DotIcon implements Icon {
        private final Color color;

        DotIcon(Color color) {
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            g2.setColor(color);
            g2.fillOval(x, y + 1, 8, 8);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 8;
        }

        @Override
        public int getIconHeight() {
            return 10;
        }
    }
}
