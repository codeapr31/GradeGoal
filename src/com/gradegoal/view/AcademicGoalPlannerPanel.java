package com.gradegoal.view;

import com.gradegoal.service.AcademicDataStore;
import com.gradegoal.service.GoalPredictor;
import com.gradegoal.view.components.ModernButton;
import com.gradegoal.view.components.NavIcon;
import com.gradegoal.view.components.RoundedPanel;
import com.gradegoal.view.components.SegmentButton;
import com.gradegoal.view.components.UiFactory;

import javax.swing.ButtonGroup;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.util.function.Consumer;

/**
 * Section 2: Academic Goal Planner, with two features switched by a segmented control:
 * the Subject Grade Goal Predictor and the Desired SGPA Planner.
 */
public class AcademicGoalPlannerPanel extends BaseSectionPanel {

    private static final String PREDICTOR = "predictor";
    private static final String SGPA_PLANNER = "sgpa";

    private final SubjectGoalPredictorPanel predictorPanel;
    private final DesiredSgpaPlannerPanel sgpaPlannerPanel;
    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = UiFactory.transparent(cards);
    private final SegmentButton predictorButton;
    private final SegmentButton plannerButton;

    public AcademicGoalPlannerPanel(AcademicDataStore store, GoalPredictor predictor, Consumer<String> navigator) {
        super(store, "Academic Goal Planner",
                "Set a target and find out exactly what you need to score in your SEE exams.");

        ModernButton reset = new ModernButton("Reset Planner", ModernButton.Variant.DANGER, NavIcon.Type.RESET);
        reset.setToolTipText("Clear the desired SGPA and the 'SEE completed' ticks (subject marks are kept)");
        reset.addActionListener(e -> onReset());
        addHeaderAction(reset);

        predictorPanel = new SubjectGoalPredictorPanel(store, predictor, navigator);
        sgpaPlannerPanel = new DesiredSgpaPlannerPanel(store, predictor);
        cardPanel.add(predictorPanel, PREDICTOR);
        cardPanel.add(sgpaPlannerPanel, SGPA_PLANNER);

        predictorButton = new SegmentButton("Subject Grade Goal Predictor", NavIcon.Type.TARGET);
        plannerButton = new SegmentButton("Desired SGPA Planner", NavIcon.Type.CALCULATOR);
        predictorButton.setToolTipText("Minimum SEE marks needed for a grade in one subject");
        plannerButton.setToolTipText("SEE targets in remaining subjects for a desired SGPA");
        ButtonGroup group = new ButtonGroup();
        group.add(predictorButton);
        group.add(plannerButton);
        predictorButton.addActionListener(e -> cards.show(cardPanel, PREDICTOR));
        plannerButton.addActionListener(e -> cards.show(cardPanel, SGPA_PLANNER));
        predictorButton.setSelected(true);

        RoundedPanel segmented = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 4, 4), Theme.CARD, 16);
        segmented.setBorderColor(Theme.BORDER);
        segmented.add(predictorButton);
        segmented.add(plannerButton);
        JPanel segmentRow = UiFactory.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        segmentRow.setBorder(new EmptyBorder(0, 0, 18, 0));
        segmentRow.add(segmented);

        JPanel body = UiFactory.transparent(new BorderLayout());
        body.add(segmentRow, BorderLayout.NORTH);
        body.add(cardPanel, BorderLayout.CENTER);
        setBody(body);
    }

    /** Opens the Desired SGPA Planner tab directly (used from the dashboard). */
    public void showSgpaPlanner() {
        plannerButton.setSelected(true);
        cards.show(cardPanel, SGPA_PLANNER);
    }

    private void onReset() {
        int answer = JOptionPane.showConfirmDialog(this,
                "Reset the Academic Goal Planner?\n\n• Desired SGPA will be cleared\n"
                        + "• All 'SEE completed' ticks will be removed\n• Desired grade goes back to O\n\n"
                        + "Your subject marks will NOT be changed.",
                "Reset Academic Goal Planner", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            sgpaPlannerPanel.clearField();
            predictorPanel.reset();
            store.resetGoalPlanner(null);
        }
    }

    @Override
    public void onSubjectDataChanged(Object source) {
        predictorPanel.onSubjectDataChanged(source);
        sgpaPlannerPanel.onSubjectDataChanged(source);
    }

    @Override
    public String getNavigationTitle() {
        return "Goal Planner";
    }

    @Override
    public NavIcon.Type getNavigationIcon() {
        return NavIcon.Type.TARGET;
    }
}
