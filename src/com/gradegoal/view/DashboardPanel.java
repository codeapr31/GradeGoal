package com.gradegoal.view;

import com.gradegoal.model.SemesterSummary;
import com.gradegoal.model.SgpaGoalResult;
import com.gradegoal.service.AcademicDataStore;
import com.gradegoal.service.GoalPredictor;
import com.gradegoal.service.SGPACalculator;
import com.gradegoal.util.DisplayFormat;
import com.gradegoal.view.components.GoalProgressBar;
import com.gradegoal.view.components.ModernButton;
import com.gradegoal.view.components.NavIcon;
import com.gradegoal.view.components.RoundedPanel;
import com.gradegoal.view.components.ScrollablePanel;
import com.gradegoal.view.components.StatCard;
import com.gradegoal.view.components.StatusBadge;
import com.gradegoal.view.components.UiFactory;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/** Overview screen: key numbers, goal progress, performance chart and quick access. */
public class DashboardPanel extends BaseSectionPanel {

    private final SGPACalculator sgpaCalculator;
    private final GoalPredictor predictor;

    private final StatCard sgpaCard;
    private final StatCard subjectsCard;
    private final StatCard creditsCard;
    private final StatCard desiredCard;
    private final StatusBadge goalBadge = new StatusBadge();
    private final GoalProgressBar progressBar = new GoalProgressBar();
    private final JTextArea goalMessage = UiFactory.wrappingText("", 14, Theme.TEXT);
    private final JLabel goalDetails = UiFactory.muted(" ", 13);
    private final ChartPanel chart = new ChartPanel();

    public DashboardPanel(AcademicDataStore store, SGPACalculator sgpaCalculator, GoalPredictor predictor,
                          Consumer<String> navigator) {
        super(store, "Dashboard", "Your semester at a glance — performance, goal and progress.");
        this.sgpaCalculator = sgpaCalculator;
        this.predictor = predictor;

        sgpaCard = new StatCard("Current SGPA", "Semester SGPA from the SGPA Calculator", Theme.CYAN, false);
        subjectsCard = new StatCard("Total Subjects", "Subjects entered this semester", Theme.ACCENT, false);
        creditsCard = new StatCard("Total Credits", "Sum of subject credits", Theme.PURPLE, false);
        desiredCard = new StatCard("Desired SGPA", "Target set in the Academic Goal Planner", Theme.SUCCESS, false);
        JPanel stats = UiFactory.transparent(new GridLayout(1, 4, 16, 0));
        stats.add(sgpaCard);
        stats.add(subjectsCard);
        stats.add(creditsCard);
        stats.add(desiredCard);

        // Goal progress card
        RoundedPanel goalCard = RoundedPanel.card(new BorderLayout(0, 16));
        JPanel goalHeader = UiFactory.transparent(new BorderLayout(10, 0));
        goalHeader.add(UiFactory.cardHeader("Goal progress", "Current SGPA compared with your target"), BorderLayout.WEST);
        JPanel badgeRow = UiFactory.transparent(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        badgeRow.add(goalBadge);
        goalHeader.add(badgeRow, BorderLayout.EAST);
        goalCard.add(goalHeader, BorderLayout.NORTH);
        JPanel goalBody = UiFactory.transparent(new BorderLayout(0, 14));
        goalBody.add(progressBar, BorderLayout.NORTH);
        goalBody.add(goalMessage, BorderLayout.CENTER);
        goalBody.add(goalDetails, BorderLayout.SOUTH);
        goalCard.add(goalBody, BorderLayout.CENTER);
        ModernButton openPlanner = new ModernButton("Open Goal Planner", ModernButton.Variant.SECONDARY, NavIcon.Type.TARGET);
        openPlanner.addActionListener(e -> navigator.accept(MainFrame.PLANNER_SGPA));
        JPanel goalFooter = UiFactory.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        goalFooter.add(openPlanner);
        goalCard.add(goalFooter, BorderLayout.SOUTH);

        // Chart card
        RoundedPanel chartCard = RoundedPanel.card(new BorderLayout(0, 12));
        chartCard.add(UiFactory.cardHeader("Subject performance",
                "Rounded final totals with grade boundaries (hover a bar for details)"), BorderLayout.NORTH);
        chartCard.add(chart, BorderLayout.CENTER);

        // Quick access
        JPanel quick = UiFactory.transparent(new GridLayout(1, 3, 16, 0));
        quick.add(quickCard(NavIcon.Type.CALCULATOR, "Semester SGPA Calculator",
                "Enter subjects, credits and marks. Get grades and SGPA instantly.",
                () -> navigator.accept(MainFrame.CALCULATOR)));
        quick.add(quickCard(NavIcon.Type.TARGET, "Academic Goal Planner",
                "Find the SEE marks you need for a grade or a target SGPA.",
                () -> navigator.accept(MainFrame.PLANNER)));
        quick.add(quickCard(NavIcon.Type.INFO, "About Grade Goal",
                "Grading scale, formulas and how the application works.",
                () -> navigator.accept(MainFrame.ABOUT)));

        ScrollablePanel content = new ScrollablePanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 18, 0);
        content.add(stats, c);
        c.gridy = 1;
        c.gridwidth = 1;
        c.weightx = 0.42;
        c.insets = new Insets(0, 0, 18, 18);
        content.add(goalCard, c);
        c.gridx = 1;
        c.weightx = 0.58;
        c.insets = new Insets(0, 0, 18, 0);
        content.add(chartCard, c);
        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 2;
        c.insets = new Insets(4, 2, 10, 0);
        JLabel quickTitle = UiFactory.title("Quick access", 16);
        content.add(quickTitle, c);
        c.gridy = 3;
        c.insets = new Insets(0, 0, 0, 0);
        content.add(quick, c);
        c.gridy = 4;
        c.weighty = 1;
        content.add(UiFactory.transparent(null), c);
        setBody(createScrollableBody(content));

        onSubjectDataChanged(null);
    }

    private JPanel quickCard(NavIcon.Type icon, String title, String description, Runnable action) {
        RoundedPanel card = RoundedPanel.card(new BorderLayout(14, 0));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        RoundedPanel iconTile = new RoundedPanel(new BorderLayout(), Theme.withAlpha(Theme.ACCENT, 50), 14);
        iconTile.setBorder(new EmptyBorder(12, 12, 12, 12));
        JLabel iconLabel = new JLabel(new NavIcon(icon, 22, Theme.CYAN));
        iconTile.add(iconLabel, BorderLayout.CENTER);
        JPanel iconHolder = UiFactory.transparent(new BorderLayout());
        iconHolder.add(iconTile, BorderLayout.NORTH);
        card.add(iconHolder, BorderLayout.WEST);

        JPanel text = UiFactory.transparent(new BorderLayout(0, 6));
        text.add(UiFactory.title(title, 15), BorderLayout.NORTH);
        JTextArea desc = UiFactory.wrappingText(description, 13, Theme.TEXT_MUTED);
        text.add(desc, BorderLayout.CENTER);
        JLabel open = new JLabel("Open  →");
        open.setFont(Theme.font(Font.BOLD, 13));
        open.setForeground(Theme.ACCENT);
        text.add(open, BorderLayout.SOUTH);
        card.add(text, BorderLayout.CENTER);

        MouseAdapter click = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorderColor(Theme.ACCENT);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!card.contains(e.getPoint()) || e.getSource() != card) {
                    card.setBorderColor(Theme.BORDER);
                }
            }
        };
        card.addMouseListener(click);
        desc.addMouseListener(click);
        return card;
    }

    @Override
    public void onSubjectDataChanged(Object source) {
        SemesterSummary summary = sgpaCalculator.calculate(store.getSubjects());
        sgpaCard.setValue(DisplayFormat.sgpa(summary.getSgpa()));
        sgpaCard.setSubtitle(summary.isComplete() ? "out of 10"
                : store.getSubjectCount() == 0 ? "add subjects to begin" : "complete all marks to calculate");
        subjectsCard.setValue(String.valueOf(summary.getTotalSubjects()));
        subjectsCard.setSubtitle("this semester");
        creditsCard.setValue(DisplayFormat.marks(summary.getTotalCredits()));
        creditsCard.setSubtitle("credits");
        desiredCard.setValue(DisplayFormat.sgpa(store.getDesiredSgpa()));
        desiredCard.setSubtitle(store.getDesiredSgpa() == null ? "set it in the Goal Planner" : "your target");

        SgpaGoalResult goal = predictor.planDesiredSgpa(store.getSubjects(), store.getDesiredSgpa());
        if (store.getDesiredSgpa() == null) {
            goalBadge.setStatus(null);
            goalMessage.setText("You have not set a desired SGPA yet. Open the Goal Planner to set one and see "
                    + "the SEE marks you need.");
        } else {
            goalBadge.setStatus(goal.getStatus());
            goalMessage.setText(goal.getSummaryMessage());
        }
        progressBar.setValues(summary.getSgpa(), store.getDesiredSgpa(), goal.getMaximumAchievableSgpa());
        goalDetails.setText("Required avg GP (remaining): " + DisplayFormat.sgpa(goal.getRequiredAverageGradePoint())
                + "   ·   Max achievable: " + DisplayFormat.sgpa(goal.getMaximumAchievableSgpa()));
        chart.setSubjects(store.getSubjects());
        revalidate();
    }

    @Override
    public String getNavigationTitle() {
        return "Dashboard";
    }

    @Override
    public NavIcon.Type getNavigationIcon() {
        return NavIcon.Type.DASHBOARD;
    }
}
