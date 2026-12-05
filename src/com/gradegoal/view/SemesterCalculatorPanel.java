package com.gradegoal.view;

import com.gradegoal.model.SemesterSummary;
import com.gradegoal.model.Subject;
import com.gradegoal.service.AcademicDataStore;
import com.gradegoal.service.SGPACalculator;
import com.gradegoal.util.DisplayFormat;
import com.gradegoal.util.InputValidator;
import com.gradegoal.util.SampleData;
import com.gradegoal.view.components.ModernButton;
import com.gradegoal.view.components.NavIcon;
import com.gradegoal.view.components.RoundedPanel;
import com.gradegoal.view.components.StatCard;
import com.gradegoal.view.components.TableStyler;
import com.gradegoal.view.components.UiFactory;
import com.gradegoal.view.components.ValidatingCellEditor;
import com.gradegoal.view.tables.SubjectTableModel;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableColumnModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Section 1: Semester SGPA Calculator.
 * Editable subject table + live results (CIE average, totals, grades, SGPA).
 */
public class SemesterCalculatorPanel extends BaseSectionPanel {

    private static final String HINT = "Double-click a cell to edit · Leave a mark empty if not known yet "
            + "(it is never treated as 0) · Shaded columns are calculated automatically";

    private final SGPACalculator sgpaCalculator;
    private final SubjectTableModel tableModel;
    private final JTable table;
    private final JLabel feedbackLabel;
    private final StatCard sgpaCard;
    private final StatCard subjectsCard;
    private final StatCard creditsCard;
    private final StatCard pointsCard;
    private final JLabel statusLabel;

    public SemesterCalculatorPanel(AcademicDataStore store, SGPACalculator sgpaCalculator) {
        super(store, "Semester SGPA Calculator",
                "Enter credits, CIE marks, internal marks and expected SEE marks — results update instantly.");
        this.sgpaCalculator = sgpaCalculator;

        ModernButton calculate = new ModernButton("Calculate SGPA", ModernButton.Variant.PRIMARY, NavIcon.Type.CHECK);
        calculate.setToolTipText("Check all inputs and show the semester SGPA");
        calculate.addActionListener(e -> onCalculate());
        addHeaderAction(calculate);

        feedbackLabel = new JLabel(HINT);
        feedbackLabel.setFont(Theme.font(Font.PLAIN, 12.5f));
        feedbackLabel.setForeground(Theme.TEXT_MUTED);

        tableModel = new SubjectTableModel(store, () -> store.notifyDataChanged(this), this::showFeedback);
        table = new JTable(tableModel);
        TableStyler.style(table, SubjectTableModel.TOOLTIPS);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        configureColumns();
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int column = table.columnAtPoint(e.getPoint());
                if (e.getClickCount() == 2 && column >= 0
                        && SubjectTableModel.COMPUTED_COLUMNS.contains(table.convertColumnIndexToModel(column))) {
                    showFeedback("This column is calculated automatically and cannot be edited.");
                }
            }
        });

        // ---------- Subjects card ----------
        RoundedPanel tableCard = RoundedPanel.card(new BorderLayout(0, 14));
        JPanel toolbar = UiFactory.transparent(new BorderLayout(12, 0));
        toolbar.add(UiFactory.cardHeader("Subjects", "All marks are validated: CIE 0–30 · Internal 0–20 · SEE 0–50"),
                BorderLayout.WEST);
        JPanel buttons = UiFactory.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        ModernButton add = new ModernButton("Add Subject", ModernButton.Variant.SECONDARY, NavIcon.Type.PLUS);
        ModernButton edit = new ModernButton("Edit", ModernButton.Variant.SECONDARY, NavIcon.Type.EDIT);
        ModernButton remove = new ModernButton("Remove", ModernButton.Variant.DANGER, NavIcon.Type.TRASH);
        ModernButton sample = new ModernButton("Sample Data", ModernButton.Variant.GHOST, NavIcon.Type.SAMPLE);
        ModernButton reset = new ModernButton("Reset", ModernButton.Variant.GHOST, NavIcon.Type.RESET);
        add.setToolTipText("Add a new subject");
        edit.setToolTipText("Edit the selected subject in a form");
        remove.setToolTipText("Remove the selected subject");
        sample.setToolTipText("Replace the current subjects with sample data");
        reset.setToolTipText("Remove all subjects and start again");
        add.addActionListener(e -> onAdd());
        edit.addActionListener(e -> onEdit());
        remove.addActionListener(e -> onRemove());
        sample.addActionListener(e -> onLoadSample());
        reset.addActionListener(e -> onReset());
        buttons.add(sample);
        buttons.add(reset);
        buttons.add(remove);
        buttons.add(edit);
        buttons.add(add);
        toolbar.add(buttons, BorderLayout.EAST);
        tableCard.add(toolbar, BorderLayout.NORTH);
        tableCard.add(TableStyler.scroll(table), BorderLayout.CENTER);
        tableCard.add(feedbackLabel, BorderLayout.SOUTH);

        // ---------- Result cards ----------
        sgpaCard = new StatCard("Semester SGPA", "Σ(Credits × Grade Points) / Σ(Credits)", Theme.CYAN, false);
        sgpaCard.setHighlighted(true);
        subjectsCard = new StatCard("Total Subjects", "Number of subjects entered", Theme.ACCENT, false);
        creditsCard = new StatCard("Total Credits", "Sum of all subject credits", Theme.PURPLE, false);
        pointsCard = new StatCard("Credit Points", "Σ(Credits × Grade Points) of complete subjects", Theme.SUCCESS, false);

        JPanel results = UiFactory.transparent(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.insets = new Insets(0, 0, 0, 16);
        c.gridx = 0;
        c.weightx = 1.4;
        results.add(sgpaCard, c);
        JPanel smallCards = UiFactory.transparent(new GridLayout(1, 3, 16, 0));
        smallCards.add(subjectsCard);
        smallCards.add(creditsCard);
        smallCards.add(pointsCard);
        c.gridx = 1;
        c.weightx = 3;
        c.insets = new Insets(0, 0, 0, 0);
        results.add(smallCards, c);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(Theme.font(Font.PLAIN, 13));
        statusLabel.setBorder(new EmptyBorder(10, 4, 0, 4));

        JPanel south = UiFactory.transparent(new BorderLayout());
        south.setBorder(new EmptyBorder(18, 0, 0, 0));
        south.add(results, BorderLayout.CENTER);
        south.add(statusLabel, BorderLayout.SOUTH);

        JPanel body = UiFactory.transparent(new BorderLayout());
        body.add(tableCard, BorderLayout.CENTER);
        body.add(south, BorderLayout.SOUTH);
        setBody(body);

        onSubjectDataChanged(null);
    }

    private void configureColumns() {
        TableStyler.ValueRenderer values = new TableStyler.ValueRenderer(SubjectTableModel.COMPUTED_COLUMNS);
        table.setDefaultRenderer(Object.class, values);
        table.setDefaultRenderer(com.gradegoal.model.Grade.class, new TableStyler.GradeRenderer());

        TableColumnModel columns = table.getColumnModel();
        columns.getColumn(SubjectTableModel.NAME).setCellEditor(
                new ValidatingCellEditor(ValidatingCellEditor.Kind.TEXT, "Subject name", 0, this::showFeedback));
        columns.getColumn(SubjectTableModel.CREDITS).setCellEditor(
                new ValidatingCellEditor(ValidatingCellEditor.Kind.CREDITS, "Credits", 0, this::showFeedback));
        columns.getColumn(SubjectTableModel.CIE1).setCellEditor(new ValidatingCellEditor(
                ValidatingCellEditor.Kind.MARK, "CIE 1", InputValidator.CIE_MAX, this::showFeedback));
        columns.getColumn(SubjectTableModel.CIE2).setCellEditor(new ValidatingCellEditor(
                ValidatingCellEditor.Kind.MARK, "CIE 2", InputValidator.CIE_MAX, this::showFeedback));
        columns.getColumn(SubjectTableModel.INTERNAL).setCellEditor(new ValidatingCellEditor(
                ValidatingCellEditor.Kind.MARK, "Internal marks", InputValidator.INTERNAL_MAX, this::showFeedback));
        columns.getColumn(SubjectTableModel.SEE).setCellEditor(new ValidatingCellEditor(
                ValidatingCellEditor.Kind.MARK, "Expected SEE", InputValidator.SEE_MAX, this::showFeedback));

        TableStyler.setColumnWidths(table, 230, 78, 70, 70, 95, 105, 100, 125, 130, 78, 90);
    }

    /** Shows a validation error under the table (null restores the usage hint). */
    private void showFeedback(String message) {
        if (message == null) {
            feedbackLabel.setText(HINT);
            feedbackLabel.setForeground(Theme.TEXT_MUTED);
        } else {
            feedbackLabel.setText("⚠  " + message);
            feedbackLabel.setForeground(Theme.DANGER);
        }
    }

    private void stopEditing() {
        if (table.isEditing() && !table.getCellEditor().stopCellEditing()) {
            table.getCellEditor().cancelCellEditing();
        }
    }

    private int selectedSubjectIndex(String action) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a subject in the table to " + action + ".",
                    "No subject selected", JOptionPane.INFORMATION_MESSAGE);
            return -1;
        }
        return table.convertRowIndexToModel(row);
    }

    private void onAdd() {
        stopEditing();
        Subject subject = SubjectFormDialog.showDialog(this, null);
        if (subject != null) {
            store.addSubject(subject, null);
            int last = store.getSubjectCount() - 1;
            table.getSelectionModel().setSelectionInterval(last, last);
            table.scrollRectToVisible(table.getCellRect(last, 0, true));
        }
    }

    private void onEdit() {
        stopEditing();
        int index = selectedSubjectIndex("edit");
        if (index >= 0 && SubjectFormDialog.showDialog(this, store.getSubject(index)) != null) {
            store.notifyDataChanged(null);
            table.getSelectionModel().setSelectionInterval(index, index);
        }
    }

    private void onRemove() {
        stopEditing();
        int index = selectedSubjectIndex("remove");
        if (index < 0) {
            return;
        }
        String name = store.getSubject(index).getName();
        int answer = JOptionPane.showConfirmDialog(this, "Remove \"" + name + "\" and all of its marks?",
                "Remove subject", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            store.removeSubject(index, null);
        }
    }

    private void onReset() {
        stopEditing();
        if (store.getSubjectCount() == 0) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Remove ALL subjects and marks from the SGPA Calculator?\nThis cannot be undone (unless you load a saved file).",
                "Reset SGPA Calculator", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            store.clearSubjects(null);
            showFeedback(null);
        }
    }

    private void onLoadSample() {
        stopEditing();
        if (store.getSubjectCount() > 0) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "Replace the current subjects with the sample semester?",
                    "Load sample data", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        store.replaceAll(SampleData.createSubjects(), SampleData.SAMPLE_DESIRED_SGPA, null, false);
        showFeedback(null);
    }

    private void onCalculate() {
        stopEditing();
        SemesterSummary summary = sgpaCalculator.calculate(store.getSubjects());
        updateSummary(summary);
        if (store.getSubjectCount() == 0) {
            JOptionPane.showMessageDialog(this, "No subjects have been entered yet.\nUse \"Add Subject\" to begin.",
                    "No subjects", JOptionPane.WARNING_MESSAGE);
        } else if (!summary.isComplete()) {
            JOptionPane.showMessageDialog(this, "SGPA cannot be calculated until every subject has all its marks:\n\n• "
                            + String.join("\n• ", summary.getIssues()),
                    "More information required", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Semester SGPA: " + DisplayFormat.sgpa(summary.getSgpa())
                            + "\n\nSubjects: " + summary.getTotalSubjects()
                            + "\nTotal credits: " + DisplayFormat.marks(summary.getTotalCredits())
                            + "\nCredit points Σ(C × GP): " + DisplayFormat.marks(summary.getCreditPoints()),
                    "SGPA calculated", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void updateSummary(SemesterSummary summary) {
        sgpaCard.setValue(DisplayFormat.sgpa(summary.getSgpa()));
        subjectsCard.setValue(String.valueOf(summary.getTotalSubjects()));
        creditsCard.setValue(DisplayFormat.marks(summary.getTotalCredits()));
        pointsCard.setValue(DisplayFormat.marks(summary.getCreditPoints()));

        List<String> issues = summary.getIssues();
        if (summary.isComplete()) {
            sgpaCard.setSubtitle("out of 10 · " + summary.getTotalSubjects() + " subjects");
            statusLabel.setForeground(Theme.SUCCESS);
            statusLabel.setToolTipText(null);
            statusLabel.setText("✓  SGPA calculated from the rounded final totals of all "
                    + summary.getTotalSubjects() + " subjects (credit-weighted).");
        } else {
            sgpaCard.setSubtitle(store.getSubjectCount() == 0 ? "No subjects yet" : "Incomplete marks");
            statusLabel.setForeground(Theme.WARNING);
            String text = issues.size() == 1 ? issues.get(0)
                    : issues.size() + " subjects need marks — " + String.join("  ·  ", issues);
            statusLabel.setText("⚠  SGPA not calculated: " + text);
            statusLabel.setToolTipText("<html>" + String.join("<br>", issues) + "</html>");
        }
        subjectsCard.setSubtitle(summary.getTotalSubjects() == 1 ? "subject" : "subjects");
        creditsCard.setSubtitle("credits this semester");
        pointsCard.setSubtitle("Σ(Credits × GP)");
    }

    @Override
    public void onSubjectDataChanged(Object source) {
        if (source != this) {
            if (table.isEditing()) {
                table.getCellEditor().cancelCellEditing();
            }
            int selected = table.getSelectedRow();
            tableModel.fireTableDataChanged();
            if (selected >= 0 && selected < tableModel.getRowCount()) {
                table.getSelectionModel().setSelectionInterval(selected, selected);
            }
        }
        updateSummary(sgpaCalculator.calculate(store.getSubjects()));
    }

    @Override
    public String getNavigationTitle() {
        return "SGPA Calculator";
    }

    @Override
    public NavIcon.Type getNavigationIcon() {
        return NavIcon.Type.CALCULATOR;
    }
}
