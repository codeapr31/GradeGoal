package com.gradegoal.view.components;

import com.gradegoal.view.Theme;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import javax.swing.text.DefaultCaret;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.LayoutManager;

/** Small helpers that create consistently styled labels and text blocks. */
public final class UiFactory {

    private UiFactory() {
    }

    public static JLabel title(String text, float size) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.font(Font.BOLD, size));
        label.setForeground(Theme.TEXT);
        return label;
    }

    public static JLabel muted(String text, float size) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.font(Font.PLAIN, size));
        label.setForeground(Theme.TEXT_MUTED);
        return label;
    }

    /** Small uppercase-style caption above values. */
    public static JLabel caption(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.font(Font.BOLD, 11.5f));
        label.setForeground(Theme.TEXT_MUTED);
        return label;
    }

    /** Multi-line text that wraps to the available width. */
    public static JTextArea wrappingText(String text, float size, Color color) {
        JTextArea area = new JTextArea(text);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setBorder(null);
        area.setHighlighter(null);
        area.setFont(Theme.font(Font.PLAIN, size));
        area.setForeground(color);
        // Updating the text must never scroll the page to this component.
        ((DefaultCaret) area.getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
        return area;
    }

    public static JPanel transparent(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    /** Title + subtitle block used at the top of cards. */
    public static JPanel cardHeader(String title, String subtitle) {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel titleLabel = title(title, 17);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(titleLabel);
        if (subtitle != null && !subtitle.isEmpty()) {
            JLabel sub = muted(subtitle, 13);
            sub.setBorder(new EmptyBorder(4, 0, 0, 0));
            sub.setAlignmentX(Component.LEFT_ALIGNMENT);
            header.add(sub);
        }
        return header;
    }

    /** A 1px horizontal divider line. */
    public static JComponent divider() {
        JPanel line = new JPanel();
        line.setBackground(Theme.BORDER);
        line.setOpaque(true);
        line.setPreferredSize(new java.awt.Dimension(10, 1));
        line.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 1));
        line.setBorder(BorderFactory.createEmptyBorder());
        return line;
    }
}
