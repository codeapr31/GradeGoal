package com.gradegoal.view.tables;

import com.gradegoal.model.Grade;
import com.gradegoal.model.RemainingSubjectPlan;
import com.gradegoal.util.DisplayFormat;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Desired SGPA Planner, step 2: SEE marks required in each remaining subject. */
public class RemainingPlanTableModel extends AbstractTableModel {

    public static final int GRADE = 5;
    public static final Set<Integer> COMPUTED_COLUMNS = Set.of(4, 5, 6);

    private static final String[] COLUMNS = {
            "Subject", "Credits", "CIE Average", "Internal Marks", "Required SEE", "Expected Grade", "Grade Point"
    };

    public static final String[] TOOLTIPS = {
            "Subject whose SEE exam is still remaining",
            "Subject credits (higher credits carry more weight in SGPA)",
            "(CIE 1 + CIE 2) / 2",
            "Internal marks as entered by you",
            "Minimum SEE marks (out of 50) for the expected grade, using the rounding rule",
            "Grade this subject should reach in the recommended plan",
            "Grade point of the expected grade"
    };

    private List<RemainingSubjectPlan> plans = new ArrayList<>();

    public void setPlans(List<RemainingSubjectPlan> plans) {
        this.plans = new ArrayList<>(plans);
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return plans.size();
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
    public Object getValueAt(int row, int column) {
        RemainingSubjectPlan plan = plans.get(row);
        return switch (column) {
            case 0 -> plan.getSubjectName();
            case 1 -> plan.getCredits();
            case 2 -> plan.getCieAverage();
            case 3 -> plan.getInternalMarks();
            case 4 -> plan.getRequiredSee() <= 0
                    ? "0 / 50  (secured)"
                    : DisplayFormat.marks(plan.getRequiredSee()) + " / 50";
            case GRADE -> plan.getRecommendedGrade();
            case 6 -> plan.getRecommendedGrade().getGradePoint();
            default -> null;
        };
    }
}
