package com.gradegoal.view.components;

import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.DocumentFilter;
import java.awt.Toolkit;
import java.util.regex.Pattern;

/**
 * Blocks invalid characters while typing in numeric fields:
 * only digits and a single decimal point (max 3 digits + 2 decimals) are accepted.
 */
public class NumericDocumentFilter extends DocumentFilter {

    private static final Pattern PARTIAL_NUMBER = Pattern.compile("\\d{0,3}(\\.\\d{0,2})?");

    public static void install(JTextField field) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new NumericDocumentFilter());
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String text, AttributeSet attrs)
            throws BadLocationException {
        replace(fb, offset, 0, text, attrs);
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
            throws BadLocationException {
        Document doc = fb.getDocument();
        String current = doc.getText(0, doc.getLength());
        String insert = text == null ? "" : text.trim();
        String candidate = current.substring(0, offset) + insert + current.substring(offset + length);
        if (PARTIAL_NUMBER.matcher(candidate).matches()) {
            super.replace(fb, offset, length, insert, attrs);
        } else {
            Toolkit.getDefaultToolkit().beep();
        }
    }
}
