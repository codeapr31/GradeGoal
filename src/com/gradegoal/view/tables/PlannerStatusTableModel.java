package com.gradegoal.view.tables;

import com.gradegoal.model.Grade;
import com.gradegoal.model.Subject;
import com.gradegoal.service.AcademicDataStore;
import com.gradegoal.service.GradeCalculator;
import com.gradegoal.util.DisplayFormat;

import javax.swing.table.AbstractTableModel;
import java.util.Set;

/**
 * Desired SGPA Planner, step 1: lets the student tick the subjects whose SEE is already done.
 * Only the "SEE Completed" check box is editable here; marks are edited in the SGPA Calculator.
 */
public class PlannerStatusTableModel extends AbstractTableModel {

    public static final int COMPLETED = 5;
    public static final Set<Integer> COMPUTED_COLUMNS = Set.of(2, 6);

    private static final String[] COLUMNS = {
            "Subject", "Credits", "CIE Average", "Internal Marks", "SEE Marks", "SEE Completed?", "Status / Result"
    };

    public static final String[] TOOLTIPS = {
            "Subject name",
            "Subject credits",
            "(CIE 1 + CIE 2) / 2",
            "Internal marks as entered by you",
            "Expected SEE marks (for completed subjects, enter your actual SEE score)",
            "Tick when the SEE exam of this subject is over and its marks are final",
            "Final result for completed subjects; remaining subjects are planned below"
    };

    private final AcademicDataStore store;
    private final Runnable onEdit;

    public PlannerStatusTableModel(AcademicDataStore store, Runnable onEdit) {
        this.store = store;
        this.onEdit = onEdit;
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
        return column == COMPLETED ? Boolean.class : Object.class;
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return column == COMPLETED;
    }

    @Override
    public Object getValueAt(int row, int column) {
        Subject s = store.getSubject(row);
        return switch (column) {
            case 0 -> s.getName();
            case 1 -> s.getCredits();
            case 2 -> GradeCalculator.cieAverage(s);
            case 3 -> s.getInternalMarks();
            case 4 -> s.getExpectedSee();
            case COMPLETED -> s.isSeeCompleted();
            case 6 -> describe(s);
            default -> null;
        };
    }

    private static String describe(Subject s) {
        if (!s.isSeeCompleted()) {
            return "SEE remaining";
        }
        Double total = GradeCalculator.actualFinalTotal(s);
        if (total == null) {
            return "Missing " + String.join(", ", s.getMissingFields());
        }
        Grade grade = Grade.fromActualTotal(total);
        return DisplayFormat.marks(total) + " → " + Grade.roundFinalTotal(total) + "  ·  "
                + grade.getLabel() + " (" + grade.getGradePoint() + ")";
    }

    @Override
    public void setValueAt(Object value, int row, int column) {
        if (column == COMPLETED) {
            store.getSubject(row).setSeeCompleted(Boolean.TRUE.equals(value));
            fireTableRowsUpdated(row, row);
            onEdit.run();
        }
    }
}
