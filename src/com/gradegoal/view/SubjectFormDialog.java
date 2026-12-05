package com.gradegoal.view;

import com.gradegoal.model.Subject;
import com.gradegoal.util.DisplayFormat;
import com.gradegoal.util.InputValidator;
import com.gradegoal.util.ValidationException;
import com.gradegoal.view.components.ModernButton;
import com.gradegoal.view.components.ModernTextField;
import com.gradegoal.view.components.UiFactory;

import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.KeyEvent;

/**
 * Dialog for adding a new subject or editing an existing one.
 * All values are validated together before anything is changed.
 */
public class SubjectFormDialog extends JDialog {

    private final ModernTextField nameField = new ModernTextField(22);
    private final ModernTextField creditsField = ModernTextField.numeric(6);
    private final ModernTextField cie1Field = ModernTextField.numeric(6);
    private final ModernTextField cie2Field = ModernTextField.numeric(6);
    private final ModernTextField internalField = ModernTextField.numeric(6);
    private final ModernTextField seeField = ModernTextField.numeric(6);
    private final JLabel errorLabel = new JLabel(" ");
    private final Subject existing;
    private Subject result;

    private SubjectFormDialog(Window owner, Subject existing) {
        super(owner, existing == null ? "Add Subject" : "Edit Subject", ModalityType.APPLICATION_MODAL);
        this.existing = existing;

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.CARD);
        root.setBorder(new EmptyBorder(22, 26, 20, 26));
        root.add(UiFactory.cardHeader(existing == null ? "Add a subject" : "Edit subject",
                "Leave a mark empty if you don't know it yet — it will not be treated as zero."), BorderLayout.NORTH);

        JPanel form = UiFactory.transparent(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 0, 6, 12);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        addRow(form, c, 0, "Subject name", nameField, "Required", "Name of the subject");
        addRow(form, c, 1, "Credits", creditsField, "Required, > 0", "Credits assigned to the subject");
        addRow(form, c, 2, "CIE 1", cie1Field, "out of 30", "First CIE marks (0 – 30)");
        addRow(form, c, 3, "CIE 2", cie2Field, "out of 30", "Second CIE marks (0 – 30)");
        addRow(form, c, 4, "Internal marks", internalField, "out of 20",
                "Internal marks (0 – 20). Always entered manually — never calculated from CIE.");
        addRow(form, c, 5, "Expected SEE", seeField, "out of 50", "Your expected SEE marks (0 – 50)");
        root.add(form, BorderLayout.CENTER);

        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setFont(Theme.font(Font.BOLD, 13));
        ModernButton cancel = new ModernButton("Cancel", ModernButton.Variant.SECONDARY);
        ModernButton save = new ModernButton(existing == null ? "Add Subject" : "Save Changes",
                ModernButton.Variant.PRIMARY);
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> onSave());
        JPanel buttons = UiFactory.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.add(cancel);
        buttons.add(save);
        JPanel south = UiFactory.transparent(new BorderLayout(0, 12));
        south.add(errorLabel, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);

        if (existing != null) {
            nameField.setText(existing.getName());
            creditsField.setText(DisplayFormat.editable(existing.getCredits()));
            cie1Field.setText(DisplayFormat.editable(existing.getCie1()));
            cie2Field.setText(DisplayFormat.editable(existing.getCie2()));
            internalField.setText(DisplayFormat.editable(existing.getInternalMarks()));
            seeField.setText(DisplayFormat.editable(existing.getExpectedSee()));
        }

        setContentPane(root);
        getRootPane().setDefaultButton(save);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /** Shows the dialog. Returns the new/edited subject, or null if cancelled. */
    public static Subject showDialog(Component parent, Subject existing) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        SubjectFormDialog dialog = new SubjectFormDialog(owner, existing);
        dialog.setVisible(true);
        return dialog.result;
    }

    private void addRow(JPanel form, GridBagConstraints c, int row, String label, ModernTextField field,
                        String hint, String tooltip) {
        c.gridy = row;
        c.gridx = 0;
        c.weightx = 0;
        JLabel l = new JLabel(label);
        l.setForeground(Theme.TEXT);
        l.setFont(Theme.font(Font.BOLD, 13.5f));
        form.add(l, c);
        c.gridx = 1;
        c.weightx = 1;
        field.setToolTipText(tooltip);
        form.add(field, c);
        c.gridx = 2;
        c.weightx = 0;
        form.add(UiFactory.muted(hint, 12.5f), c);
    }

    private void onSave() {
        for (ModernTextField f : new ModernTextField[]{nameField, creditsField, cie1Field, cie2Field, internalField, seeField}) {
            f.setError(false);
        }
        ModernTextField current = nameField;
        try {
            String name = InputValidator.requireSubjectName(nameField.getText());
            current = creditsField;
            double credits = InputValidator.parseCredits(creditsField.getText());
            current = cie1Field;
            Double cie1 = InputValidator.parseMark(cie1Field.getText(), InputValidator.CIE_MAX, "CIE 1");
            current = cie2Field;
            Double cie2 = InputValidator.parseMark(cie2Field.getText(), InputValidator.CIE_MAX, "CIE 2");
            current = internalField;
            Double internal = InputValidator.parseMark(internalField.getText(), InputValidator.INTERNAL_MAX,
                    "Internal marks");
            current = seeField;
            Double see = InputValidator.parseMark(seeField.getText(), InputValidator.SEE_MAX, "Expected SEE");

            if (existing == null) {
                result = new Subject(name, credits, cie1, cie2, internal, see);
            } else {
                existing.setName(name);
                existing.setCredits(credits);
                existing.setCie1(cie1);
                existing.setCie2(cie2);
                existing.setInternalMarks(internal);
                existing.setExpectedSee(see);
                result = existing;
            }
            dispose();
        } catch (ValidationException ex) {
            current.setError(true);
            current.requestFocusInWindow();
            errorLabel.setText(ex.getMessage());
        }
    }
}
