package com.gradegoal.view.components;

import com.gradegoal.util.DisplayFormat;
import com.gradegoal.util.InputValidator;
import com.gradegoal.util.ValidationException;
import com.gradegoal.view.Theme;

import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import java.awt.Component;
import java.awt.Font;
import java.awt.Toolkit;
import java.util.function.Consumer;

/**
 * Table cell editor that validates the value before accepting it.
 * Invalid input keeps the cell in edit mode with a red outline and the reason is reported.
 * An empty mark field means "not entered yet" (null), never zero.
 */
public class ValidatingCellEditor extends DefaultCellEditor {

    public enum Kind { TEXT, CREDITS, MARK }

    private static final Border NORMAL = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.ACCENT, 2), BorderFactory.createEmptyBorder(0, 10, 0, 10));
    private static final Border ERROR = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.DANGER, 2), BorderFactory.createEmptyBorder(0, 10, 0, 10));

    private final Kind kind;
    private final String fieldName;
    private final double maximum;
    private final Consumer<String> feedback;
    private Object parsedValue;

    public ValidatingCellEditor(Kind kind, String fieldName, double maximum, Consumer<String> feedback) {
        super(createField(kind));
        this.kind = kind;
        this.fieldName = fieldName;
        this.maximum = maximum;
        this.feedback = feedback;
        setClickCountToStart(2);
    }

    private static JTextField createField(Kind kind) {
        JTextField field = new JTextField();
        field.setBackground(Theme.INPUT);
        field.setForeground(Theme.TEXT);
        field.setCaretColor(Theme.TEXT);
        field.setSelectionColor(Theme.ACCENT);
        field.setSelectedTextColor(java.awt.Color.WHITE);
        field.setFont(Theme.font(Font.PLAIN, 14));
        field.setBorder(NORMAL);
        field.setHorizontalAlignment(kind == Kind.TEXT ? SwingConstants.LEFT : SwingConstants.CENTER);
        if (kind != Kind.TEXT) {
            NumericDocumentFilter.install(field);
        }
        return field;
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        JTextField field = (JTextField) super.getTableCellEditorComponent(table, null, isSelected, row, column);
        if (value == null) {
            field.setText("");
        } else if (value instanceof Number number) {
            field.setText(DisplayFormat.editable(number));
        } else {
            field.setText(value.toString());
        }
        field.setBorder(NORMAL);
        SwingUtilities.invokeLater(field::selectAll);
        return field;
    }

    @Override
    public boolean stopCellEditing() {
        JTextField field = (JTextField) getComponent();
        String text = field.getText();
        try {
            parsedValue = switch (kind) {
                case TEXT -> InputValidator.requireSubjectName(text);
                case CREDITS -> InputValidator.parseCredits(text);
                case MARK -> InputValidator.parseMark(text, maximum, fieldName);
            };
        } catch (ValidationException e) {
            field.setBorder(ERROR);
            feedback.accept(e.getMessage());
            Toolkit.getDefaultToolkit().beep();
            return false;
        }
        feedback.accept(null);
        return super.stopCellEditing();
    }

    @Override
    public Object getCellEditorValue() {
        return parsedValue;
    }
}
