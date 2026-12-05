package com.gradegoal.view.components;

import com.gradegoal.view.Theme;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

/** Vertical list of "label ........ value" rows, used for subject details and results. */
public class DetailList extends JPanel {

    public DetailList() {
        super(new GridLayout(0, 1, 0, 0));
        setOpaque(false);
    }

    /** Adds a row and returns the value label so it can be updated later. */
    public JLabel addRow(String label, String tooltip) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setBorder(new javax.swing.border.CompoundBorder(
                new MatteBorder(0, 0, 1, 0, Theme.withAlpha(Theme.BORDER, 140)),
                new EmptyBorder(9, 0, 9, 0)));
        JLabel key = UiFactory.muted(label, 13.5f);
        JLabel value = new JLabel("—");
        value.setFont(Theme.font(Font.BOLD, 14));
        value.setForeground(Theme.TEXT);
        if (tooltip != null) {
            key.setToolTipText(tooltip);
            value.setToolTipText(tooltip);
        }
        row.add(key, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        add(row);
        return value;
    }
}
