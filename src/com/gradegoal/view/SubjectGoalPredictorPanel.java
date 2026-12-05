package com.gradegoal.view;

import com.gradegoal.model.Grade;
import com.gradegoal.model.GoalStatus;
import com.gradegoal.model.Subject;
import com.gradegoal.model.SubjectGoalResult;
import com.gradegoal.service.AcademicDataStore;
import com.gradegoal.service.GoalPredictor;
import com.gradegoal.service.GradeCalculator;
import com.gradegoal.service.SubjectDataListener;
import com.gradegoal.util.DisplayFormat;
import com.gradegoal.view.components.DetailList;
import com.gradegoal.view.components.ModernButton;
import com.gradegoal.view.components.ModernComboBox;
import com.gradegoal.view.components.NavIcon;
import com.gradegoal.view.components.RoundedPanel;
import com.gradegoal.view.components.ScrollablePanel;
import com.gradegoal.view.components.StatusBadge;
import com.gradegoal.view.components.UiFactory;

import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;

/**
 * Academic Goal Planner, feature A: Subject Grade Goal Predictor.
 * Pick a subject and a desired grade to see the minimum SEE marks needed.
 */
public class SubjectGoalPredictorPanel extends JPanel implements SubjectDataListener {

    private static final String EMPTY_CARD = "empty";
    private static final String CONTENT_CARD = "content";

    private final AcademicDataStore store;
    private final GoalPredictor predictor;
    private final CardLayout cards = new CardLayout();

    private final DefaultComboBoxModel<Subject> subjectModel = new DefaultComboBoxModel<>();
    private final ModernComboBox<Subject> subjectCombo = new ModernComboBox<>();
    private final ModernComboBox<Grade> gradeCombo = new ModernComboBox<>();
    private boolean updatingCombo;

    private final JLabel creditsValue;
    private final JLabel cie1Value;
    private final JLabel cie2Value;
    private final JLabel cieAverageValue;
    private final JLabel internalValue;
    private final JLabel securedValue;
    private final JLabel expectedSeeValue;

    private final StatusBadge badge = new StatusBadge();
    private final JLabel requiredSeeValue = new JLabel("—");
    private final JLabel requiredSeeCaption = UiFactory.muted("Minimum SEE marks required", 13.5f);
    private final JLabel actualTotalValue;
    private final JLabel roundedTotalValue;
    private final JLabel expectedGradeValue;
    private final JLabel expectedGradePointValue;
    private final JLabel maxTotalValue;
    private final JLabel maxGradeValue;
    private final JTextArea messageText = UiFactory.wrappingText("", 14, Theme.TEXT);

    public SubjectGoalPredictorPanel(AcademicDataStore store, GoalPredictor predictor, Consumer<String> navigator) {
        super();
        this.store = store;
        this.predictor = predictor;
        setOpaque(false);
        setLayout(cards);

        // ---------- Empty state ----------
        RoundedPanel empty = RoundedPanel.card(new BorderLayout(0, 14));
        empty.setBorder(new EmptyBorder(40, 40, 40, 40));
        empty.add(UiFactory.cardHeader("No subjects available",
                "Add your subjects and marks in the Semester SGPA Calculator to use the grade predictor."),
                BorderLayout.CENTER);
        ModernButton open = new ModernButton("Open SGPA Calculator", ModernButton.Variant.PRIMARY, NavIcon.Type.CALCULATOR);
        open.addActionListener(e -> navigator.accept(MainFrame.CALCULATOR));
        JPanel openRow = UiFactory.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        openRow.add(open);
        empty.add(openRow, BorderLayout.SOUTH);
        JPanel emptyWrapper = UiFactory.transparent(new BorderLayout());
        emptyWrapper.add(empty, BorderLayout.NORTH);

        // ---------- Input card ----------
        RoundedPanel inputCard = RoundedPanel.card(null);
        inputCard.setLayout(new BoxLayout(inputCard, BoxLayout.Y_AXIS));
        addLeft(inputCard, UiFactory.cardHeader("Choose your target", "Marks are taken from the SGPA Calculator"));
        inputCard.add(spacer(18));
        addLeft(inputCard, UiFactory.caption("SUBJECT"));
        inputCard.add(spacer(6));
        subjectCombo.setModel(subjectModel);
        subjectCombo.setLabeler(s -> s.getName() + "   (" + DisplayFormat.marks(s.getCredits()) + " credits)");
        subjectCombo.setToolTipText("Select the subject to analyse");
        subjectCombo.addActionListener(e -> {
            if (!updatingCombo) {
                updatePrediction();
            }
        });
        addLeft(inputCard, subjectCombo);
        inputCard.add(spacer(14));
        addLeft(inputCard, UiFactory.caption("DESIRED GRADE"));
        inputCard.add(spacer(6));
        for (Grade grade : Grade.values()) {
            gradeCombo.addItem(grade);
        }
        gradeCombo.setLabeler(Grade::getDisplayName);
        gradeCombo.setToolTipText("The grade you want to achieve in this subject");
        gradeCombo.addActionListener(e -> updatePrediction());
        addLeft(inputCard, gradeCombo);
        inputCard.add(spacer(22));
        addLeft(inputCard, UiFactory.caption("SUBJECT DETAILS"));
        inputCard.add(spacer(4));
        DetailList details = new DetailList();
        creditsValue = details.addRow("Credits", null);
        cie1Value = details.addRow("CIE 1", "out of 30");
        cie2Value = details.addRow("CIE 2", "out of 30");
        cieAverageValue = details.addRow("CIE average", "(CIE 1 + CIE 2) / 2, out of 30");
        internalValue = details.addRow("Internal marks", "Exactly as you entered them (out of 20)");
        securedValue = details.addRow("Secured before SEE", "CIE average + internal marks, out of 50");
        expectedSeeValue = details.addRow("Your expected SEE", "Expected SEE entered in the calculator");
        addLeft(inputCard, details);
        inputCard.add(spacer(10));
        JTextArea note = UiFactory.wrappingText(
                "Internal marks are used exactly as you entered them. Change marks in the SGPA Calculator — "
                        + "this prediction updates automatically.", 12.5f, Theme.TEXT_MUTED);
        addLeft(inputCard, note);

        // ---------- Result card ----------
        RoundedPanel resultCard = RoundedPanel.card(null);
        resultCard.setLayout(new BoxLayout(resultCard, BoxLayout.Y_AXIS));
        JPanel resultHeader = UiFactory.transparent(new BorderLayout(10, 0));
        resultHeader.add(UiFactory.cardHeader("Prediction", "Uses the nearest-whole-number rounding rule"),
                BorderLayout.WEST);
        JPanel badgeRow = UiFactory.transparent(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        badgeRow.add(badge);
        resultHeader.add(badgeRow, BorderLayout.EAST);
        addLeft(resultCard, resultHeader);
        resultCard.add(spacer(20));

        RoundedPanel highlight = new RoundedPanel(new BorderLayout(0, 4), Theme.CARD_RAISED, 16);
        highlight.setBorder(new EmptyBorder(18, 20, 18, 20));
        requiredSeeValue.setFont(Theme.font(Font.BOLD, 44));
        requiredSeeValue.setForeground(Theme.TEXT);
        highlight.add(requiredSeeCaption, BorderLayout.NORTH);
        highlight.add(requiredSeeValue, BorderLayout.CENTER);
        addLeft(resultCard, highlight);
        resultCard.add(spacer(16));
        addLeft(resultCard, messageText);
        resultCard.add(spacer(16));

        JPanel twoColumns = UiFactory.transparent(new java.awt.GridLayout(1, 2, 24, 0));
        JPanel atRequired = UiFactory.transparent(new BorderLayout(0, 4));
        atRequired.add(UiFactory.caption("AT THE REQUIRED SEE"), BorderLayout.NORTH);
        DetailList requiredList = new DetailList();
        actualTotalValue = requiredList.addRow("Actual final total", "CIE average + internal + SEE");
        roundedTotalValue = requiredList.addRow("Rounded final total", "Nearest whole number (.5 rounds up)");
        expectedGradeValue = requiredList.addRow("Expected grade", null);
        expectedGradePointValue = requiredList.addRow("Expected grade point", null);
        atRequired.add(requiredList, BorderLayout.CENTER);

        JPanel atMaximum = UiFactory.transparent(new BorderLayout(0, 4));
        atMaximum.add(UiFactory.caption("IF YOU SCORE 50 / 50 IN SEE"), BorderLayout.NORTH);
        DetailList maxList = new DetailList();
        maxTotalValue = maxList.addRow("Maximum final total", "Secured marks + 50");
        maxGradeValue = maxList.addRow("Maximum achievable grade", null);
        atMaximum.add(maxList, BorderLayout.CENTER);
        twoColumns.add(atRequired);
        twoColumns.add(atMaximum);
        addLeft(resultCard, twoColumns);

        // ---------- Layout ----------
        ScrollablePanel content = new ScrollablePanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.anchor = GridBagConstraints.NORTH;
        c.gridy = 0;
        c.gridx = 0;
        c.weightx = 0.38;
        c.insets = new Insets(0, 0, 0, 18);
        content.add(inputCard, c);
        c.gridx = 1;
        c.weightx = 0.62;
        c.insets = new Insets(0, 0, 0, 0);
        content.add(resultCard, c);
        c.gridy = 1;
        c.gridx = 0;
        c.gridwidth = 2;
        c.weighty = 1;
        content.add(UiFactory.transparent(null), c);

        add(emptyWrapper, EMPTY_CARD);
        add(BaseSectionPanel.createScrollableBody(content), CONTENT_CARD);
        onSubjectDataChanged(null);
    }

    private static void addLeft(JPanel panel, java.awt.Component component) {
        if (component instanceof javax.swing.JComponent jc) {
            jc.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        panel.add(component);
    }

    private static Component spacer(int height) {
        return javax.swing.Box.createVerticalStrut(height);
    }

    /** Resets the desired grade to O (used by "Reset Planner"). */
    public void reset() {
        gradeCombo.setSelectedItem(Grade.O);
    }

    @Override
    public void onSubjectDataChanged(Object source) {
        Subject selected = (Subject) subjectCombo.getSelectedItem();
        updatingCombo = true;
        subjectModel.removeAllElements();
        for (Subject subject : store.getSubjects()) {
            subjectModel.addElement(subject);
        }
        if (selected != null && store.getSubjects().contains(selected)) {
            subjectModel.setSelectedItem(selected);
        } else if (subjectModel.getSize() > 0) {
            subjectModel.setSelectedItem(subjectModel.getElementAt(0));
        }
        updatingCombo = false;
        cards.show(this, store.getSubjectCount() == 0 ? EMPTY_CARD : CONTENT_CARD);
        updatePrediction();
    }

    private void updatePrediction() {
        Subject subject = (Subject) subjectCombo.getSelectedItem();
        Grade target = (Grade) gradeCombo.getSelectedItem();
        if (subject == null || target == null) {
            return;
        }

        creditsValue.setText(DisplayFormat.marks(subject.getCredits()));
        cie1Value.setText(DisplayFormat.marksOutOf(subject.getCie1(), 30));
        cie2Value.setText(DisplayFormat.marksOutOf(subject.getCie2(), 30));
        cieAverageValue.setText(DisplayFormat.marksOutOf(GradeCalculator.cieAverage(subject), 30));
        internalValue.setText(DisplayFormat.marksOutOf(subject.getInternalMarks(), 20));
        securedValue.setText(DisplayFormat.marksOutOf(GradeCalculator.securedMarks(subject), 50));
        Double expectedTotal = GradeCalculator.actualFinalTotal(subject);
        expectedSeeValue.setText(subject.getExpectedSee() == null ? "Not entered"
                : DisplayFormat.marks(subject.getExpectedSee()) + "  →  " + GradeCalculator.grade(subject).getLabel()
                + " (" + DisplayFormat.marks(expectedTotal) + ")");

        SubjectGoalResult result = predictor.predictSubjectGoal(subject, target);
        badge.setStatus(result.getStatus());
        messageText.setText(result.getStatus() == GoalStatus.MORE_INFO_REQUIRED
                ? result.getMissingInformation().get(0) + " " + result.getSummaryMessage()
                : result.getSummaryMessage());

        Color statusColor = Theme.statusColor(result.getStatus());
        switch (result.getStatus()) {
            case ACHIEVABLE -> {
                requiredSeeCaption.setText("Minimum SEE marks required"
                        + (result.getRequiredSee() % 1 != 0
                        ? "   ·   " + result.getRequiredSeeWholeMarks() + " if SEE is awarded in whole marks" : ""));
                requiredSeeValue.setText(DisplayFormat.marks(result.getRequiredSee()) + " / 50");
            }
            case ALREADY_ACHIEVED -> {
                requiredSeeCaption.setText("Minimum SEE marks required — already secured");
                requiredSeeValue.setText("0 / 50");
            }
            case NOT_ACHIEVABLE -> {
                requiredSeeCaption.setText("SEE marks that would be required (SEE is out of 50)");
                requiredSeeValue.setText(DisplayFormat.marks(result.getRequiredSee()) + " / 50");
            }
            default -> {
                requiredSeeCaption.setText("Minimum SEE marks required");
                requiredSeeValue.setText("—");
            }
        }
        requiredSeeValue.setForeground(statusColor);

        Grade atRequired = result.getGradeAtRequiredSee();
        actualTotalValue.setText(DisplayFormat.marksOutOf(result.getActualTotalAtRequiredSee(), 100));
        roundedTotalValue.setText(result.getRoundedTotalAtRequiredSee() == null ? DisplayFormat.EMPTY
                : result.getRoundedTotalAtRequiredSee() + " / 100");
        expectedGradeValue.setText(atRequired == null
                ? (result.getStatus() == GoalStatus.NOT_ACHIEVABLE ? "Not reachable" : DisplayFormat.EMPTY)
                : atRequired.getLabel());
        expectedGradeValue.setForeground(atRequired == null ? Theme.TEXT_MUTED : Theme.gradeColor(atRequired));
        expectedGradePointValue.setText(atRequired == null ? DisplayFormat.EMPTY
                : String.valueOf(atRequired.getGradePoint()));

        Grade maxGrade = result.getMaximumAchievableGrade();
        maxTotalValue.setText(result.getMaximumPossibleTotal() == null ? DisplayFormat.EMPTY
                : DisplayFormat.marks(result.getMaximumPossibleTotal()) + "  →  " + result.getMaximumRoundedTotal());
        maxGradeValue.setText(maxGrade == null ? DisplayFormat.EMPTY
                : maxGrade.getLabel() + "  (" + maxGrade.getGradePoint() + " GP)");
        maxGradeValue.setForeground(maxGrade == null ? Theme.TEXT_MUTED : Theme.gradeColor(maxGrade));
    }
}
