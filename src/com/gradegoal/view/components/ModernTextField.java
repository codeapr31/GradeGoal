package com.gradegoal.view.components;

import com.gradegoal.view.Theme;

import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;

/** Rounded text field with focus/error outline and optional placeholder text. */
public class ModernTextField extends JTextField {

    private boolean error;
    private String placeholder;

    public ModernTextField(int columns) {
        super(columns);
        setOpaque(false);
        setBackground(Theme.INPUT);
        setForeground(Theme.TEXT);
        setCaretColor(Theme.TEXT);
        setSelectionColor(Theme.ACCENT);
        setSelectedTextColor(Color.WHITE);
        setFont(Theme.font(Font.PLAIN, 15));
        setBorder(new EmptyBorder(9, 12, 9, 12));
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

    /** Creates a field that only accepts numbers (digits and one decimal point). */
    public static ModernTextField numeric(int columns) {
        ModernTextField field = new ModernTextField(columns);
        NumericDocumentFilter.install(field);
        return field;
    }

    public void setError(boolean error) {
        this.error = error;
        repaint();
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        RoundRectangle2D shape = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 12, 12);
        g2.setColor(getBackground());
        g2.fill(shape);
        g2.dispose();

        super.paintComponent(g);

        Graphics2D g3 = (Graphics2D) g.create();
        Theme.antialias(g3);
        if (placeholder != null && getText().isEmpty() && !hasFocus()) {
            Insets in = getInsets();
            g3.setColor(Theme.TEXT_DIM);
            g3.setFont(getFont());
            g3.drawString(placeholder, in.left, (getHeight() + g3.getFontMetrics().getAscent()
                    - g3.getFontMetrics().getDescent()) / 2);
        }
        g3.setColor(error ? Theme.DANGER : hasFocus() ? Theme.ACCENT : Theme.BORDER);
        g3.setStroke(new BasicStroke(error || hasFocus() ? 1.6f : 1f));
        g3.draw(shape);
        g3.dispose();
    }
}
