package com.gradegoal.view;

import com.gradegoal.service.AcademicDataStore;
import com.gradegoal.service.SubjectDataListener;
import com.gradegoal.view.components.ModernScrollBarUI;
import com.gradegoal.view.components.NavIcon;
import com.gradegoal.view.components.UiFactory;

import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;

/**
 * Abstract parent of every screen (Dashboard, SGPA Calculator, Goal Planner, About).
 *
 * Inheritance: the page header, padding and scrolling are built once here.
 * Abstraction / polymorphism: MainFrame works with BaseSectionPanel references only and
 * calls the overridden methods (navigation title, icon, data refresh) without knowing
 * which concrete screen it is talking to.
 */
public abstract class BaseSectionPanel extends JPanel implements SubjectDataListener {

    protected final AcademicDataStore store;
    private final JPanel headerActions;

    protected BaseSectionPanel(AcademicDataStore store, String title, String subtitle) {
        super(new BorderLayout());
        this.store = store;
        setBackground(Theme.BACKGROUND);
        setOpaque(true);
        setBorder(new EmptyBorder(26, 32, 24, 32));

        JPanel header = UiFactory.transparent(new BorderLayout(16, 0));
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        JPanel titles = UiFactory.transparent(null);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel titleLabel = UiFactory.title(title, 26);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subtitleLabel = UiFactory.muted(subtitle, 14);
        subtitleLabel.setBorder(new EmptyBorder(4, 0, 0, 0));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(titleLabel);
        titles.add(subtitleLabel);

        headerActions = UiFactory.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        header.add(titles, BorderLayout.CENTER);
        header.add(headerActions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
    }

    /** Adds a button (or other component) to the right side of the page header. */
    protected void addHeaderAction(JComponent component) {
        headerActions.add(component);
    }

    /** Sets the main content of the page. */
    protected void setBody(JComponent body) {
        add(body, BorderLayout.CENTER);
    }

    /** Wraps content in a vertically scrolling, width-tracking scroll pane. */
    protected static JScrollPane createScrollableBody(JComponent content) {
        JScrollPane scroll = new JScrollPane(content);
        ModernScrollBarUI.apply(scroll, Theme.BACKGROUND);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    /** Called by MainFrame whenever this screen becomes visible. */
    public void onSectionShown() {
        onSubjectDataChanged(null);
    }

    /** Text shown in the sidebar. */
    public abstract String getNavigationTitle();

    /** Icon shown in the sidebar. */
    public abstract NavIcon.Type getNavigationIcon();

    /** Every screen decides for itself how to refresh when subject data changes. */
    @Override
    public abstract void onSubjectDataChanged(Object source);
}
