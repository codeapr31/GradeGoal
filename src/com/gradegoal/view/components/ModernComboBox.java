package com.gradegoal.view.components;

import com.gradegoal.view.Theme;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Function;

/**
 * Rounded dark drop-down list.
 *
 * @param <T> type of the items (e.g. Subject or Grade)
 */
public class ModernComboBox<T> extends JComboBox<T> {

    private Function<T, String> labeler = String::valueOf;

    public ModernComboBox() {
        setOpaque(false);
        setBackground(Theme.INPUT);
        setForeground(Theme.TEXT);
        setFont(Theme.font(Font.PLAIN, 14.5f));
        setBorder(new EmptyBorder(6, 12, 6, 6));
        setMaximumRowCount(10);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setRenderer(new ItemRenderer());
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
    }

    /** Decides how an item is shown (e.g. Grade -> "O – 10 grade points"). */
    public void setLabeler(Function<T, String> labeler) {
        this.labeler = labeler;
        repaint();
    }

    @Override
    public void updateUI() {
        setUI(new ModernComboBoxUI());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        RoundRectangle2D shape = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 12, 12);
        g2.setColor(Theme.INPUT);
        g2.fill(shape);
        g2.dispose();
        super.paintComponent(g);
        Graphics2D g3 = (Graphics2D) g.create();
        Theme.antialias(g3);
        g3.setColor(hasFocus() || isPopupVisible() ? Theme.ACCENT : Theme.BORDER);
        g3.setStroke(new BasicStroke(hasFocus() ? 1.6f : 1f));
        g3.draw(shape);
        g3.dispose();
    }

    private final class ItemRenderer extends DefaultListCellRenderer {
        @Override
        @SuppressWarnings("unchecked")
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            setText(value == null ? "" : labeler.apply((T) value));
            setFont(ModernComboBox.this.getFont());
            setForeground(Theme.TEXT);
            if (index == -1) {
                setOpaque(false);
                setBorder(new EmptyBorder(0, 0, 0, 0));
            } else {
                setOpaque(true);
                setBackground(isSelected ? Theme.SELECTION : Theme.CARD_RAISED);
                setBorder(new EmptyBorder(9, 12, 9, 12));
            }
            return this;
        }
    }

    /** UI delegate: transparent value area, custom chevron, dark popup. */
    private static final class ModernComboBoxUI extends BasicComboBoxUI {

        @Override
        protected JButton createArrowButton() {
            JButton button = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    Theme.antialias(g2);
                    g2.setColor(Theme.TEXT_MUTED);
                    g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2 - 2;
                    int cy = getHeight() / 2;
                    Path2D chevron = new Path2D.Float();
                    chevron.moveTo(cx - 5, cy - 2.5);
                    chevron.lineTo(cx, cy + 2.5);
                    chevron.lineTo(cx + 5, cy - 2.5);
                    g2.draw(chevron);
                    g2.dispose();
                }
            };
            button.setBorder(BorderFactory.createEmptyBorder());
            button.setContentAreaFilled(false);
            button.setFocusPainted(false);
            button.setOpaque(false);
            return button;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            // background is painted by ModernComboBox itself (rounded)
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox) {
                @Override
                protected JScrollPane createScroller() {
                    JScrollPane scroller = super.createScroller();
                    ModernScrollBarUI.apply(scroller, Theme.CARD_RAISED);
                    return scroller;
                }
            };
            popup.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
            return popup;
        }
    }
}
