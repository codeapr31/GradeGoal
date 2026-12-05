package com.gradegoal.view;

import com.gradegoal.model.Grade;
import com.gradegoal.model.GoalStatus;
import com.gradegoal.model.SgpaGoalResult;
import com.gradegoal.service.AcademicDataStore;
import com.gradegoal.service.GoalPredictor;
import com.gradegoal.service.SubjectDataListener;
import com.gradegoal.util.DisplayFormat;
import com.gradegoal.util.InputValidator;
import com.gradegoal.util.ValidationException;
import com.gradegoal.view.components.GoalProgressBar;
import com.gradegoal.view.components.ModernTextField;
import com.gradegoal.view.components.RoundedPanel;
import com.gradegoal.view.components.ScrollablePanel;
import com.gradegoal.view.components.StatCard;
import com.gradegoal.view.components.StatusBadge;
import com.gradegoal.view.components.TableStyler;
import com.gradegoal.view.components.UiFactory;
import com.gradegoal.view.tables.PlannerStatusTableModel;
import com.gradegoal.view.tables.RemainingPlanTableModel;

import javax.swing.DefaultCellEditor;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

/**
 * Academic Goal Planner, feature B: Desired SGPA Planner.
 * The student enters a desired SGPA, marks which subjects are finished, and gets SEE targets
 * for the remaining subjects.
 */
public class DesiredSgpaPlannerPanel extends JPanel implements SubjectDataListener {

    private final AcademicDataStore store;
    private final GoalPredictor predictor;

    private final ModernTextField desiredField = ModernTextField.numeric(6);
    private final JLabel fieldError = new JLabel(" ");
    private boolean syncingField;

    private final StatusBadge badge = new StatusBadge();
    private final JTextArea messageText = UiFactory.wrappingText("", 14, Theme.TEXT);
    private final JTextArea missingText = UiFactory.wrappingText("", 13.5f, Theme.WARNING);
    private final GoalProgressBar progressBar = new GoalProgressBar();
    private final JLabel progressLegend = UiFactory.muted(" ", 13);

    private final StatCard currentCard;
    private final StatCard desiredCard;
    private final StatCard differenceCard;
    private final StatCard requiredAverageCard;
    private final StatCard maximumCard;
    private final StatCard completedCard;
    private final StatCard remainingCard;
    private final StatCard projectedCard;

    private final PlannerStatusTableModel statusModel;
    private final JTable statusTable;
    private final RemainingPlanTableModel planModel = new RemainingPlanTableModel();
    private final JTable planTable;
    private final JTextArea recommendationText = UiFactory.wrappingText("", 13.5f, Theme.TEXT_MUTED);

    public DesiredSgpaPlannerPanel(AcademicDataStore store, GoalPredictor predictor) {
        this.store = store;
        this.predictor = predictor;
        setOpaque(false);
        setLayout(new BorderLayout());

        // ---------- Target card ----------
        RoundedPanel targetCard = RoundedPanel.card(new BorderLayout(0, 14));
        targetCard.add(UiFactory.cardHeader("Set your target", "Any SGPA between 0 and 10"), BorderLayout.NORTH);
        JPanel targetBody = UiFactory.transparent(new BorderLayout(0, 10));
        JPanel fieldRow = UiFactory.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        JLabel fieldLabel = UiFactory.title("Desired SGPA", 15);
        fieldLabel.setBorder(new EmptyBorder(0, 0, 0, 14));
        desiredField.setFont(Theme.font(Font.BOLD, 18));
        desiredField.setHorizontalAlignment(SwingConstants.CENTER);
        desiredField.setPlaceholder("e.g. 8.5");
        desiredField.setToolTipText("Enter the SGPA you want to achieve this semester (0 – 10)");
        desiredField.setPreferredSize(new Dimension(120, 44));
        desiredField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                onDesiredTyped();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                onDesiredTyped();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                onDesiredTyped();
            }
        });
        fieldRow.add(fieldLabel);
        fieldRow.add(desiredField);
        fieldError.setFont(Theme.font(Font.BOLD, 12.5f));
        fieldError.setForeground(Theme.DANGER);
        JPanel badgeRow = UiFactory.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeRow.add(badge);
        JPanel texts = UiFactory.transparent(new BorderLayout(0, 8));
        texts.add(badgeRow, BorderLayout.NORTH);
        texts.add(messageText, BorderLayout.CENTER);
        texts.add(missingText, BorderLayout.SOUTH);
        JPanel fieldBlock = UiFactory.transparent(new BorderLayout(0, 4));
        fieldBlock.add(fieldRow, BorderLayout.NORTH);
        fieldBlock.add(fieldError, BorderLayout.SOUTH);
        targetBody.add(fieldBlock, BorderLayout.NORTH);
        targetBody.add(texts, BorderLayout.CENTER);
        targetCard.add(targetBody, BorderLayout.CENTER);

        // ---------- Progress card ----------
        RoundedPanel progressCard = RoundedPanel.card(new BorderLayout(0, 16));
        progressCard.add(UiFactory.cardHeader("Current vs desired SGPA",
                "Current SGPA uses your expected SEE marks from the calculator"), BorderLayout.NORTH);
        progressCard.add(progressBar, BorderLayout.CENTER);
        progressCard.add(progressLegend, BorderLayout.SOUTH);

        // ---------- Metric cards ----------
        currentCard = new StatCard("Current SGPA", "SGPA from the Semester SGPA Calculator", Theme.ACCENT, true);
        desiredCard = new StatCard("Desired SGPA", "Your target SGPA", Theme.CYAN, true);
        differenceCard = new StatCard("SGPA Difference", "Desired SGPA − current SGPA", Theme.PURPLE, true);
        requiredAverageCard = new StatCard("Required Avg GP", "Credit-weighted average grade point needed in the "
                + "remaining subjects", Theme.WARNING, true);
        maximumCard = new StatCard("Max Achievable", "SGPA if every remaining SEE is 50 / 50", Theme.SUCCESS, true);
        completedCard = new StatCard("Completed", "Subjects whose SEE is already over", Theme.ACCENT, true);
        remainingCard = new StatCard("Remaining", "Subjects whose SEE is still remaining", Theme.ORANGE, true);
        projectedCard = new StatCard("Plan SGPA", "SGPA reached by following the recommended plan", Theme.CYAN, true);
        JPanel metrics = UiFactory.transparent(new GridLayout(2, 4, 14, 14));
        metrics.add(currentCard);
        metrics.add(desiredCard);
        metrics.add(differenceCard);
        metrics.add(requiredAverageCard);
        metrics.add(maximumCard);
        metrics.add(projectedCard);
        metrics.add(completedCard);
        metrics.add(remainingCard);

        // ---------- Step 1: subject status ----------
        statusModel = new PlannerStatusTableModel(store, () -> store.notifyDataChanged(this));
        statusTable = new JTable(statusModel);
        TableStyler.style(statusTable, PlannerStatusTableModel.TOOLTIPS);
        statusTable.setDefaultRenderer(Object.class, new TableStyler.ValueRenderer(PlannerStatusTableModel.COMPUTED_COLUMNS));
        statusTable.setDefaultRenderer(Boolean.class, new TableStyler.BooleanRenderer());
        JCheckBox editorBox = new JCheckBox();
        editorBox.setHorizontalAlignment(SwingConstants.CENTER);
        editorBox.setBackground(Theme.SELECTION);
        statusTable.setDefaultEditor(Boolean.class, new DefaultCellEditor(editorBox));
        TableStyler.setColumnWidths(statusTable, 240, 70, 100, 110, 100, 130, 230);
        RoundedPanel statusCard = RoundedPanel.card(new BorderLayout(0, 14));
        statusCard.add(UiFactory.cardHeader("Step 1 · Mark completed subjects",
                "Tick a subject when its SEE is over — its SEE marks are then treated as final. "
                        + "Edit marks in the SGPA Calculator."), BorderLayout.NORTH);
        statusCard.add(TableStyler.withoutScroll(statusTable), BorderLayout.CENTER);

        // ---------- Step 2: remaining subject plan ----------
        planTable = new JTable(planModel);
        TableStyler.style(planTable, RemainingPlanTableModel.TOOLTIPS);
        planTable.setDefaultRenderer(Object.class, new TableStyler.ValueRenderer(RemainingPlanTableModel.COMPUTED_COLUMNS));
        planTable.setDefaultRenderer(Grade.class, new TableStyler.GradeRenderer());
        planTable.setRowSelectionAllowed(false);
        TableStyler.setColumnWidths(planTable, 240, 70, 100, 110, 150, 120, 100);
        RoundedPanel planCard = RoundedPanel.card(new BorderLayout(0, 12));
        planCard.add(UiFactory.cardHeader("Step 2 · SEE targets for remaining subjects",
                "Minimum SEE marks for each subject, using real grade boundaries and subject credits"),
                BorderLayout.NORTH);
        JPanel planBody = UiFactory.transparent(new BorderLayout(0, 12));
        planBody.add(recommendationText, BorderLayout.NORTH);
        planBody.add(TableStyler.withoutScroll(planTable), BorderLayout.CENTER);
        planCard.add(planBody, BorderLayout.CENTER);

        // ---------- Page layout ----------
        ScrollablePanel content = new ScrollablePanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 0.42;
        c.insets = new Insets(0, 0, 18, 18);
        content.add(targetCard, c);
        c.gridx = 1;
        c.weightx = 0.58;
        c.insets = new Insets(0, 0, 18, 0);
        content.add(progressCard, c);
        c.gridx = 0;
        c.gridwidth = 2;
        c.gridy = 1;
        content.add(metrics, c);
        c.gridy = 2;
        content.add(statusCard, c);
        c.gridy = 3;
        content.add(planCard, c);
        c.gridy = 4;
        c.weighty = 1;
        content.add(UiFactory.transparent(null), c);
        add(BaseSectionPanel.createScrollableBody(content), BorderLayout.CENTER);

        onSubjectDataChanged(null);
    }

    /** Clears the desired-SGPA field (used by "Reset Planner"). */
    public void clearField() {
        syncingField = true;
        desiredField.setText("");
        desiredField.setError(false);
        fieldError.setText(" ");
        syncingField = false;
    }

    private void onDesiredTyped() {
        if (syncingField) {
            return;
        }
        try {
            Double value = InputValidator.parseSgpa(desiredField.getText(), "Desired SGPA");
            desiredField.setError(false);
            fieldError.setText(" ");
            store.setDesiredSgpa(value, this);
        } catch (ValidationException e) {
            desiredField.setError(true);
            fieldError.setText(e.getMessage());
        }
    }

    @Override
    public void onSubjectDataChanged(Object source) {
        if (source != this) {
            syncFieldFromStore();
            if (statusTable.isEditing()) {
                statusTable.getCellEditor().cancelCellEditing();
            }
            statusModel.fireTableDataChanged();
        }
        refreshResults();
    }

    private void syncFieldFromStore() {
        Double stored = store.getDesiredSgpa();
        Double typed;
        try {
            typed = InputValidator.parseSgpa(desiredField.getText(), "Desired SGPA");
        } catch (ValidationException e) {
            typed = null;
        }
        if (stored == null ? !desiredField.getText().isBlank() && typed != null : !stored.equals(typed)) {
            syncingField = true;
            desiredField.setText(DisplayFormat.editable(stored));
            desiredField.setError(false);
            fieldError.setText(" ");
            syncingField = false;
        }
    }

    private void refreshResults() {
        SgpaGoalResult result = predictor.planDesiredSgpa(store.getSubjects(), store.getDesiredSgpa());
        GoalStatus status = result.getStatus();

        badge.setStatus(status);
        messageText.setText(result.getSummaryMessage());
        missingText.setText(result.getMissingInformation().isEmpty() ? ""
                : "• " + String.join("\n• ", result.getMissingInformation()));
        missingText.setVisible(!result.getMissingInformation().isEmpty());

        progressBar.setValues(result.getCurrentSgpa(), result.getDesiredSgpa(), result.getMaximumAchievableSgpa());
        progressLegend.setText("Current " + DisplayFormat.sgpa(result.getCurrentSgpa())
                + "   ·   Desired " + DisplayFormat.sgpa(result.getDesiredSgpa())
                + "   ·   Maximum achievable " + DisplayFormat.sgpa(result.getMaximumAchievableSgpa()));

        currentCard.setValue(DisplayFormat.sgpa(result.getCurrentSgpa()));
        currentCard.setSubtitle(result.getCurrentSgpa() == null ? "needs all expected SEE marks" : "from calculator");
        desiredCard.setValue(DisplayFormat.sgpa(result.getDesiredSgpa()));
        desiredCard.setSubtitle(result.getDesiredSgpa() == null ? "enter a target" : "your target");
        Double difference = result.getSgpaDifference();
        differenceCard.setValue(DisplayFormat.signed(difference));
        differenceCard.setSubtitle(difference == null ? " " : difference > 0 ? "still to gain" : "at or above target");
        differenceCard.setValueColor(difference == null ? Theme.TEXT : difference > 0 ? Theme.WARNING : Theme.SUCCESS);
        requiredAverageCard.setValue(DisplayFormat.sgpa(result.getRequiredAverageGradePoint()));
        requiredAverageCard.setSubtitle("in remaining subjects");
        maximumCard.setValue(DisplayFormat.sgpa(result.getMaximumAchievableSgpa()));
        maximumCard.setSubtitle("with 50 / 50 in every SEE");
        projectedCard.setValue(DisplayFormat.sgpa(result.getProjectedSgpa()));
        projectedCard.setSubtitle(status == GoalStatus.NOT_ACHIEVABLE ? "best possible" : "recommended plan");
        completedCard.setValue(String.valueOf(result.getCompletedSubjectCount()));
        completedCard.setSubtitle(DisplayFormat.marks(result.getCompletedCredits()) + " credits");
        remainingCard.setValue(String.valueOf(result.getRemainingSubjectCount()));
        remainingCard.setSubtitle(DisplayFormat.marks(result.getRemainingCredits()) + " credits");

        planModel.setPlans(result.getRemainingPlans());
        recommendationText.setText(buildRecommendation(result));
        revalidate();
        repaint();
    }

    private String buildRecommendation(SgpaGoalResult result) {
        switch (result.getStatus()) {
            case MORE_INFO_REQUIRED:
                return "Complete the information listed above to see the SEE targets for each remaining subject.";
            case ALREADY_ACHIEVED:
                return result.getRemainingPlans().isEmpty()
                        ? "Every subject is completed and your goal is met."
                        : "Your goal is already secured. The table shows the grade each remaining subject is guaranteed "
                        + "even with 0 in SEE — every extra mark only raises your SGPA.";
            case NOT_ACHIEVABLE:
                return result.getRemainingPlans().isEmpty()
                        ? "There are no remaining subjects left to improve."
                        : "The table shows the best possible result in each remaining subject (SEE needed for the highest "
                        + "reachable grade). Following it gives the maximum SGPA of "
                        + DisplayFormat.sgpa(result.getMaximumAchievableSgpa()) + ". Try a lower target.";
            case ACHIEVABLE:
            default:
                String text = "Recommended plan: the combination of grades that reaches your goal with the least total "
                        + "SEE effort, spread so no subject needs an unnecessarily high score. Higher-credit subjects "
                        + "count more towards SGPA.";
                Grade uniform = result.getUniformTargetGrade();
                if (uniform != null) {
                    text += " Simple rule of thumb: getting at least grade " + uniform.getLabel() + " ("
                            + uniform.getGradePoint() + " GP) in every remaining subject also reaches the goal.";
                }
                return text;
        }
    }
}
