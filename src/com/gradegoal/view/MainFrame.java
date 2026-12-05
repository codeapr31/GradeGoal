package com.gradegoal.view;

import com.gradegoal.service.AcademicDataStore;
import com.gradegoal.service.FileStorageService;
import com.gradegoal.service.GoalPredictor;
import com.gradegoal.service.SGPACalculator;
import com.gradegoal.util.SampleData;
import com.gradegoal.view.components.AppLogo;
import com.gradegoal.view.components.ModernButton;
import com.gradegoal.view.components.NavButton;
import com.gradegoal.view.components.NavIcon;
import com.gradegoal.view.components.UiFactory;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Main application window: sidebar navigation on the left, the selected section on the right.
 */
public class MainFrame extends JFrame {

    public static final String DASHBOARD = "dashboard";
    public static final String CALCULATOR = "calculator";
    public static final String PLANNER = "planner";
    public static final String PLANNER_SGPA = "planner-sgpa";
    public static final String ABOUT = "about";

    private final AcademicDataStore store;
    private final FileStorageService storage;
    private final CardLayout cards = new CardLayout();
    private final JPanel contentPanel = new JPanel(cards);
    private final Map<String, BaseSectionPanel> sections = new LinkedHashMap<>();
    private final Map<String, NavButton> navButtons = new HashMap<>();
    private final ButtonGroup navGroup = new ButtonGroup();
    private final JLabel saveStatus = UiFactory.muted(" ", 12);
    private File currentFile;

    public MainFrame(AcademicDataStore store, FileStorageService storage) {
        super("Grade Goal – Student Academic Goal Planning System");
        this.store = store;
        this.storage = storage;
        this.currentFile = storage.getDefaultFile();

        SGPACalculator sgpaCalculator = new SGPACalculator();
        GoalPredictor goalPredictor = new GoalPredictor(sgpaCalculator);

        // Every section is stored and used through the abstract BaseSectionPanel type (polymorphism).
        register(DASHBOARD, new DashboardPanel(store, sgpaCalculator, goalPredictor, this::showSection));
        register(CALCULATOR, new SemesterCalculatorPanel(store, sgpaCalculator));
        register(PLANNER, new AcademicGoalPlannerPanel(store, goalPredictor, this::showSection));
        register(ABOUT, new AboutPanel(store));
        store.addListener(source -> updateSaveStatus());

        contentPanel.setBackground(Theme.BACKGROUND);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);
        setContentPane(root);

        setIconImage(AppLogo.createImage(64));
        setMinimumSize(new Dimension(1180, 720));
        setSize(1440, 900);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                onExit();
            }
        });

        loadInitialData();
        showSection(DASHBOARD);
    }

    private void register(String key, BaseSectionPanel section) {
        sections.put(key, section);
        contentPanel.add(section, key);
        store.addListener(section);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setBorder(new javax.swing.border.CompoundBorder(
                new MatteBorder(0, 0, 0, 1, Theme.BORDER), new EmptyBorder(26, 18, 22, 18)));
        sidebar.setPreferredSize(new Dimension(258, 10));

        JPanel brand = UiFactory.transparent(new BorderLayout(12, 0));
        brand.add(new AppLogo(44), BorderLayout.WEST);
        JPanel brandText = UiFactory.transparent(new BorderLayout(0, 2));
        brandText.add(UiFactory.title("Grade Goal", 19), BorderLayout.NORTH);
        brandText.add(UiFactory.muted("Academic Goal Planner", 12), BorderLayout.SOUTH);
        brand.add(brandText, BorderLayout.CENTER);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(34));

        sidebar.add(sectionCaption("MENU"));
        sidebar.add(Box.createVerticalStrut(8));
        for (Map.Entry<String, BaseSectionPanel> entry : sections.entrySet()) {
            BaseSectionPanel section = entry.getValue();
            NavButton button = new NavButton(section.getNavigationTitle(), section.getNavigationIcon());
            button.addActionListener(e -> showSection(entry.getKey()));
            navGroup.add(button);
            navButtons.put(entry.getKey(), button);
            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(4));
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(sectionCaption("DATA"));
        sidebar.add(Box.createVerticalStrut(8));
        ModernButton save = new ModernButton("Save Data", ModernButton.Variant.SECONDARY, NavIcon.Type.SAVE);
        ModernButton load = new ModernButton("Load Data", ModernButton.Variant.GHOST, NavIcon.Type.LOAD);
        save.setToolTipText("Save all subjects, marks and goals to a file on this computer");
        load.setToolTipText("Load previously saved data from a file");
        save.addActionListener(e -> onSave());
        load.addActionListener(e -> onLoad());
        for (ModernButton b : new ModernButton[]{save, load}) {
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            b.setHorizontalAlignment(ModernButton.LEFT);
            sidebar.add(b);
            sidebar.add(Box.createVerticalStrut(6));
        }
        saveStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveStatus.setBorder(new EmptyBorder(6, 4, 0, 0));
        sidebar.add(saveStatus);
        return sidebar;
    }

    private static JLabel sectionCaption(String text) {
        JLabel label = UiFactory.caption(text);
        label.setForeground(Theme.TEXT_DIM);
        label.setBorder(new EmptyBorder(0, 6, 0, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    /** Switches to a section (PLANNER_SGPA opens the Goal Planner on its SGPA tab). */
    public void showSection(String key) {
        String sectionKey = key;
        if (PLANNER_SGPA.equals(key)) {
            sectionKey = PLANNER;
            ((AcademicGoalPlannerPanel) sections.get(PLANNER)).showSgpaPlanner();
        }
        BaseSectionPanel section = sections.get(sectionKey);
        if (section == null) {
            return;
        }
        cards.show(contentPanel, sectionKey);
        navButtons.get(sectionKey).setSelected(true);
        section.onSectionShown();
    }

    private void loadInitialData() {
        File file = storage.getDefaultFile();
        if (file.isFile()) {
            try {
                FileStorageService.SavedData data = storage.load(file);
                store.replaceAll(data.getSubjects(), data.getDesiredSgpa(), null, true);
                saveStatus.setText("Loaded saved data");
                saveStatus.setForeground(Theme.TEXT_MUTED);
                return;
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
                        "Your saved data could not be loaded:\n" + e.getMessage() + "\n\nSample data is shown instead.",
                        "Load failed", JOptionPane.WARNING_MESSAGE));
            }
        }
        store.replaceAll(SampleData.createSubjects(), SampleData.SAMPLE_DESIRED_SGPA, null, true);
        saveStatus.setText("Sample data loaded");
        saveStatus.setForeground(Theme.TEXT_MUTED);
    }

    private void updateSaveStatus() {
        saveStatus.setText(store.hasUnsavedChanges() ? "● Unsaved changes" : "All changes saved");
        saveStatus.setForeground(store.hasUnsavedChanges() ? Theme.WARNING : Theme.TEXT_MUTED);
    }

    private JFileChooser createChooser() {
        File folder = currentFile.getAbsoluteFile().getParentFile();
        if (folder != null && !folder.exists()) {
            folder.mkdirs();
        }
        JFileChooser chooser = new JFileChooser(folder);
        chooser.setFileFilter(new FileNameExtensionFilter("Grade Goal data (*.json)", "json"));
        chooser.setSelectedFile(currentFile);
        return chooser;
    }

    /** Saves to the chosen file. Returns true on success. */
    private boolean onSave() {
        JFileChooser chooser = createChooser();
        chooser.setDialogTitle("Save Grade Goal data");
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return false;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".json")) {
            file = new File(file.getParentFile(), file.getName() + ".json");
        }
        return saveTo(file, true);
    }

    private boolean saveTo(File file, boolean confirm) {
        try {
            storage.save(store.getSubjects(), store.getDesiredSgpa(), file);
            currentFile = file;
            store.markSaved();
            updateSaveStatus();
            if (confirm) {
                JOptionPane.showMessageDialog(this, "Your data was saved to:\n" + file.getAbsolutePath(),
                        "Saved", JOptionPane.INFORMATION_MESSAGE);
            }
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save the file:\n" + e.getMessage(),
                    "Save failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void onLoad() {
        if (store.hasUnsavedChanges()) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "Loading a file replaces your current subjects and goals.\nUnsaved changes will be lost. Continue?",
                    "Load data", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        JFileChooser chooser = createChooser();
        chooser.setDialogTitle("Load Grade Goal data");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        try {
            FileStorageService.SavedData data = storage.load(file);
            store.replaceAll(data.getSubjects(), data.getDesiredSgpa(), null, true);
            currentFile = file;
            updateSaveStatus();
            JOptionPane.showMessageDialog(this, "Loaded " + data.getSubjects().size() + " subject(s) from:\n"
                    + file.getAbsolutePath(), "Data loaded", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not load the file:\n" + e.getMessage(),
                    "Load failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onExit() {
        if (store.hasUnsavedChanges()) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "Save your changes before exiting?\n(" + currentFile.getAbsolutePath() + ")",
                    "Exit Grade Goal", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (answer == JOptionPane.CANCEL_OPTION || answer == JOptionPane.CLOSED_OPTION) {
                return;
            }
            if (answer == JOptionPane.YES_OPTION && !saveTo(currentFile, false)) {
                return;
            }
        }
        dispose();
        System.exit(0);
    }
}
