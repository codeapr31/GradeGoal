package com.gradegoal.view;

import com.gradegoal.model.Grade;
import com.gradegoal.service.AcademicDataStore;
import com.gradegoal.view.components.AppLogo;
import com.gradegoal.view.components.NavIcon;
import com.gradegoal.view.components.RoundedPanel;
import com.gradegoal.view.components.ScrollablePanel;
import com.gradegoal.view.components.UiFactory;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

/** About section: application name, purpose, grading scale and formulas. */
public class AboutPanel extends BaseSectionPanel {

    public static final String VERSION = "1.0";

    public AboutPanel(AcademicDataStore store) {
        super(store, "About", "What Grade Goal does and how it calculates your results.");

        // Intro card
        RoundedPanel intro = RoundedPanel.card(new BorderLayout(20, 0));
        intro.add(new AppLogo(72), BorderLayout.WEST);
        JPanel introText = UiFactory.transparent(new BorderLayout(0, 8));
        JLabel name = UiFactory.title("Grade Goal – Student Academic Goal Planning System", 20);
        introText.add(name, BorderLayout.NORTH);
        introText.add(UiFactory.wrappingText("Version " + VERSION + ". Grade Goal helps engineering students "
                + "calculate their semester SGPA, track subject-wise performance, set academic goals and find out "
                + "exactly which SEE marks they need to reach them. All data stays on your computer in a small "
                + "JSON file — no internet or database required.", 14, Theme.TEXT_MUTED), BorderLayout.CENTER);
        intro.add(introText, BorderLayout.CENTER);

        // Grading scale card
        RoundedPanel scale = RoundedPanel.card(new BorderLayout(0, 14));
        scale.add(UiFactory.cardHeader("Grading scale", "Grades always use the ROUNDED final total"),
                BorderLayout.NORTH);
        JPanel grid = UiFactory.transparent(new GridLayout(0, 3));
        addScaleRow(grid, "Rounded marks", "Grade", "Grade point", true, Theme.TEXT_MUTED);
        for (Grade grade : Grade.values()) {
            addScaleRow(grid, grade.getRangeText(), grade.getLabel(), String.valueOf(grade.getGradePoint()),
                    false, Theme.gradeColor(grade));
        }
        scale.add(grid, BorderLayout.CENTER);

        // Formulas card
        RoundedPanel formulas = RoundedPanel.card(new BorderLayout(0, 14));
        formulas.add(UiFactory.cardHeader("How results are calculated", null), BorderLayout.NORTH);
        JTextArea formulaText = UiFactory.wrappingText(
                "CIE Average = (CIE 1 + CIE 2) / 2  ·  out of 30\n"
                        + "Internal Marks = entered manually by you  ·  out of 20, never calculated\n"
                        + "Actual Final Total = CIE Average + Internal Marks + SEE  ·  out of 100\n"
                        + "Rounded Final Total = nearest whole number (.5 and above rounds up)\n"
                        + "Grade & Grade Point = from the rounded total, e.g. 89.5 → 90 → O (10), 49.5 → 50 → C (5)\n"
                        + "SGPA = Σ(Credits × Grade Points) / Σ(Credits)\n\n"
                        + "Goal Planner: the lowest actual total that rounds into a grade is (grade minimum − 0.5), "
                        + "so grade O needs 89.5. Required SEE = 89.5 − CIE Average − Internal Marks. "
                        + "The Desired SGPA Planner checks real grade combinations for the remaining subjects, "
                        + "weighted by their credits, so it never promises a target that the grade boundaries make "
                        + "impossible.", 14, Theme.TEXT);
        formulaText.setFont(Theme.font(Font.PLAIN, 14));
        formulas.add(formulaText, BorderLayout.CENTER);

        // Usage card
        RoundedPanel usage = RoundedPanel.card(new BorderLayout(0, 14));
        usage.add(UiFactory.cardHeader("Getting started", null), BorderLayout.NORTH);
        usage.add(UiFactory.wrappingText(
                "1.  Open the SGPA Calculator and add your subjects (or edit the sample data).\n"
                        + "2.  Enter credits, CIE 1, CIE 2, internal marks and the SEE marks you expect.\n"
                        + "3.  Open the Goal Planner: predict the SEE needed for a grade, or set a desired SGPA "
                        + "and tick the subjects whose SEE is already over.\n"
                        + "4.  Use Save Data in the sidebar to keep your inputs; Load Data restores them.",
                14, Theme.TEXT), BorderLayout.CENTER);

        ScrollablePanel content = new ScrollablePanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 18, 0);
        content.add(intro, c);
        c.gridy = 1;
        c.gridwidth = 1;
        c.weightx = 0.4;
        c.insets = new Insets(0, 0, 18, 18);
        content.add(scale, c);
        c.gridx = 1;
        c.weightx = 0.6;
        c.insets = new Insets(0, 0, 18, 0);
        content.add(formulas, c);
        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 2;
        content.add(usage, c);
        c.gridy = 3;
        c.weighty = 1;
        content.add(UiFactory.transparent(null), c);
        setBody(createScrollableBody(content));
    }

    private static void addScaleRow(JPanel grid, String marks, String grade, String points, boolean header,
                                    java.awt.Color gradeColor) {
        String[] values = {marks, grade, points};
        for (int i = 0; i < values.length; i++) {
            JLabel label = new JLabel(values[i]);
            label.setFont(Theme.font(header || i == 1 ? Font.BOLD : Font.PLAIN, header ? 12.5f : 14));
            label.setForeground(header ? Theme.TEXT_MUTED : i == 1 ? gradeColor : Theme.TEXT);
            label.setBorder(new javax.swing.border.CompoundBorder(
                    new MatteBorder(0, 0, 1, 0, Theme.withAlpha(Theme.BORDER, 150)), new EmptyBorder(8, 4, 8, 4)));
            grid.add(label);
        }
    }

    @Override
    public void onSubjectDataChanged(Object source) {
        // Static content – nothing to refresh.
    }

    @Override
    public String getNavigationTitle() {
        return "About";
    }

    @Override
    public NavIcon.Type getNavigationIcon() {
        return NavIcon.Type.INFO;
    }
}
