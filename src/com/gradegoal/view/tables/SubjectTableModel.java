package com.gradegoal.view.tables;

import com.gradegoal.model.Grade;
import com.gradegoal.model.Subject;
import com.gradegoal.service.AcademicDataStore;
import com.gradegoal.service.GradeCalculator;
import com.gradegoal.util.ValidationException;

import javax.swing.table.AbstractTableModel;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Table model of the Semester SGPA Calculator. Editable columns write straight into the
 * Subject objects (which validate); calculated columns are always computed fresh.
 */
public class SubjectTableModel extends AbstractTableModel {

    public static final int NAME = 0;
    public static final int CREDITS = 1;
    public static final int CIE1 = 2;
    public static final int CIE2 = 3;
    public static final int CIE_AVERAGE = 4;
    public static final int INTERNAL = 5;
    public static final int SEE = 6;
    public static final int ACTUAL_TOTAL = 7;
    public static final int ROUNDED_TOTAL = 8;
    public static final int GRADE = 9;
    public static final int GRADE_POINT = 10;

    public static final Set<Integer> COMPUTED_COLUMNS = Set.of(CIE_AVERAGE, ACTUAL_TOTAL, ROUNDED_TOTAL, GRADE, GRADE_POINT);

    private static final String[] COLUMNS = {
            "Subject Name", "Credits", "CIE 1", "CIE 2", "CIE Average", "Internal Marks",
            "Expected SEE", "Actual Final Total", "Rounded Final Total", "Grade", "Grade Point"
    };

    public static final String[] TOOLTIPS = {
            "Name of the subject (double-click to edit)",
            "Credits assigned to the subject (positive number)",
            "First CIE marks, out of 30",
            "Second CIE marks, out of 30",
            "Calculated automatically: (CIE 1 + CIE 2) / 2, out of 30",
            "Internal marks out of 20 — always entered manually, never calculated",
            "Your expected SEE marks, out of 50",
            "CIE Average + Internal Marks + Expected SEE, out of 100 (with decimals)",
            "Actual final total rounded to the nearest whole number (.5 rounds up)",
            "Letter grade from the ROUNDED final total",
            "Grade point from the ROUNDED final total"
    };

    private final AcademicDataStore store;
    private final Runnable onEdit;
    private final Consumer<String> feedback;

    public SubjectTableModel(AcademicDataStore store, Runnable onEdit, Consumer<String> feedback) {
        this.store = store;
        this.onEdit = onEdit;
        this.feedback = feedback;
    }

    @Override
    public int getRowCount() {
        return store.getSubjectCount();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return column == GRADE ? Grade.class : Object.class;
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return !COMPUTED_COLUMNS.contains(column);
    }

    @Override
    public Object getValueAt(int row, int column) {
        Subject s = store.getSubject(row);
        return switch (column) {
            case NAME -> s.getName();
            case CREDITS -> s.getCredits();
            case CIE1 -> s.getCie1();
            case CIE2 -> s.getCie2();
            case CIE_AVERAGE -> GradeCalculator.cieAverage(s);
            case INTERNAL -> s.getInternalMarks();
            case SEE -> s.getExpectedSee();
            case ACTUAL_TOTAL -> GradeCalculator.actualFinalTotal(s);
            case ROUNDED_TOTAL -> GradeCalculator.roundedFinalTotal(s);
            case GRADE -> GradeCalculator.grade(s);
            case GRADE_POINT -> GradeCalculator.gradePoint(s);
            default -> null;
        };
    }

    @Override
    public void setValueAt(Object value, int row, int column) {
        Subject s = store.getSubject(row);
        try {
            switch (column) {
                case NAME -> s.setName((String) value);
                case CREDITS -> s.setCredits((Double) value);
                case CIE1 -> s.setCie1((Double) value);
                case CIE2 -> s.setCie2((Double) value);
                case INTERNAL -> s.setInternalMarks((Double) value);
                case SEE -> s.setExpectedSee((Double) value);
                default -> {
                    return;
                }
            }
        } catch (ValidationException e) {
            feedback.accept(e.getMessage());
            return;
        }
        fireTableRowsUpdated(row, row);
        onEdit.run();
    }
}
