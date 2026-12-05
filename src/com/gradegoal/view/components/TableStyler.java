package com.gradegoal.view.components;

import com.gradegoal.model.Grade;
import com.gradegoal.util.DisplayFormat;
import com.gradegoal.view.Theme;

import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.Set;

/** Shared styling and cell renderers for every table in the application. */
public final class TableStyler {

    private TableStyler() {
    }

    /** Applies the dark table style and attaches a header that shows column tool tips. */
    public static void style(JTable table, String[] headerTooltips) {
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(Theme.CARD);
        table.setForeground(Theme.TEXT);
        table.setSelectionBackground(Theme.SELECTION);
        table.setSelectionForeground(Theme.TEXT);
        table.setFont(Theme.font(Font.PLAIN, 14));
        table.setFillsViewportHeight(true);
        table.setFocusable(true);
        table.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        table.setSurrendersFocusOnKeystroke(true);

        JTableHeader header = new JTableHeader(table.getColumnModel()) {
            @Override
            public String getToolTipText(MouseEvent e) {
                int column = columnAtPoint(e.getPoint());
                if (headerTooltips == null || column < 0) {
                    return null;
                }
                int model = table.convertColumnIndexToModel(column);
                return model < headerTooltips.length ? headerTooltips[model] : null;
            }
        };
        header.setToolTipText("");
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new HeaderRenderer());
        header.setPreferredSize(new Dimension(10, 50));
        header.setBackground(Theme.CARD_RAISED);
        table.setTableHeader(header);
    }

    /** Puts the table in a styled scroll pane. */
    public static JScrollPane scroll(JTable table) {
        JScrollPane pane = new JScrollPane(table);
        ModernScrollBarUI.apply(pane, Theme.CARD);
        return pane;
    }

    /**
     * Shows a table without its own scroll bar (header on top, all rows visible).
     * Used inside pages that already scroll as a whole.
     */
    public static JPanel withoutScroll(JTable table) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(table.getTableHeader(), BorderLayout.NORTH);
        panel.add(table, BorderLayout.CENTER);
        return panel;
    }

    public static void setColumnWidths(JTable table, int... widths) {
        TableColumnModel columns = table.getColumnModel();
        for (int i = 0; i < widths.length && i < columns.getColumnCount(); i++) {
            columns.getColumn(i).setPreferredWidth(widths[i]);
            // Narrow numeric columns keep a sensible minimum so short headers stay readable.
            columns.getColumn(i).setMinWidth(i == 0 ? 150 : Math.min(widths[i], 78));
        }
    }

    static Color rowBackground(boolean selected, boolean computed, int row) {
        if (selected) {
            return Theme.SELECTION;
        }
        if (computed) {
            return row % 2 == 0 ? Theme.COMPUTED_CELL : new Color(0x16203B);
        }
        return row % 2 == 0 ? Theme.CARD : Theme.ROW_ALT;
    }

    /** Column header: muted bold text with a bottom divider. */
    public static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setFont(Theme.font(Font.BOLD, 12.5f));
            // Long headers wrap onto two lines instead of being cut off with "...".
            String text = String.valueOf(value);
            int available = table.getColumnModel().getColumn(column).getWidth() - 20;
            if (text.contains(" ") && getFontMetrics(getFont()).stringWidth(text) > available) {
                int middle = text.length() / 2;
                int split = text.lastIndexOf(' ', middle);
                int after = text.indexOf(' ', middle);
                if (split < 0 || (after >= 0 && after - middle < middle - split)) {
                    split = after;
                }
                String align = column == 0 ? "left" : "center";
                setText("<html><div style='text-align:" + align + "'>" + text.substring(0, split) + "<br>"
                        + text.substring(split + 1) + "</div></html>");
            }
            setForeground(Theme.TEXT_MUTED);
            setBackground(Theme.CARD_RAISED);
            setOpaque(true);
            setHorizontalAlignment(column == 0 ? SwingConstants.LEFT : SwingConstants.CENTER);
            setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER),
                    column == 0 ? new EmptyBorder(0, 14, 0, 8) : new EmptyBorder(0, 6, 0, 6)));
            return this;
        }
    }

    /**
     * Formats numbers ("25.5"), shows "—" for missing values, tints calculated columns and
     * alternates row colours.
     */
    public static class ValueRenderer extends DefaultTableCellRenderer {
        private final Set<Integer> computedColumns;

        public ValueRenderer(Set<Integer> computedColumns) {
            this.computedColumns = computedColumns;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            int modelColumn = table.convertColumnIndexToModel(column);
            boolean computed = computedColumns.contains(modelColumn);
            super.getTableCellRendererComponent(table, format(value), isSelected, false, row, column);
            setOpaque(true);
            setBackground(rowBackground(isSelected, computed, row));
            setForeground(value == null ? Theme.TEXT_DIM : computed ? new Color(0xBFD0FF) : Theme.TEXT);
            setFont(Theme.font(modelColumn == 0 || computed ? Font.BOLD : Font.PLAIN, 14));
            setHorizontalAlignment(modelColumn == 0 ? SwingConstants.LEFT : SwingConstants.CENTER);
            setBorder(new EmptyBorder(0, 14, 0, 14));
            return this;
        }

        private static String format(Object value) {
            if (value == null) {
                return DisplayFormat.EMPTY;
            }
            if (value instanceof Number number) {
                return DisplayFormat.marks(number);
            }
            return value.toString();
        }
    }

    /** Shows a grade as a coloured pill. */
    public static class GradeRenderer extends DefaultTableCellRenderer {
        private Grade grade;
        private Color background;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, "", isSelected, false, row, column);
            grade = value instanceof Grade g ? g : null;
            background = rowBackground(isSelected, true, row);
            setText(grade == null ? DisplayFormat.EMPTY : grade.getLabel());
            setForeground(grade == null ? Theme.TEXT_DIM : Theme.gradeColor(grade));
            setFont(Theme.font(Font.BOLD, 13.5f));
            setHorizontalAlignment(SwingConstants.CENTER);
            setOpaque(false);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            g2.setColor(background);
            g2.fillRect(0, 0, getWidth(), getHeight());
            if (grade != null) {
                FontMetrics fm = g2.getFontMetrics(getFont());
                int w = Math.max(44, fm.stringWidth(getText()) + 24);
                int h = 24;
                Color c = Theme.gradeColor(grade);
                g2.setColor(Theme.withAlpha(c, 40));
                g2.fill(new RoundRectangle2D.Float((getWidth() - w) / 2f, (getHeight() - h) / 2f, w, h, h, h));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Centered check box for Boolean columns. */
    public static class BooleanRenderer extends JCheckBox implements TableCellRenderer {
        public BooleanRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorderPainted(false);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            setSelected(Boolean.TRUE.equals(value));
            setBackground(rowBackground(isSelected, false, row));
            return this;
        }
    }
}
