package com.gradegoal.view;

import com.gradegoal.model.Grade;
import com.gradegoal.model.GoalStatus;
import com.gradegoal.view.components.CheckIcon;

import javax.swing.BorderFactory;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.List;

/**
 * Colours, fonts and the global dark look of the application.
 * Uses only standard Swing (a custom Metal theme), so no external library is required.
 */
public final class Theme {

    public static final Color BACKGROUND = new Color(0x0E1322);
    public static final Color SIDEBAR = new Color(0x0A0E1A);
    public static final Color CARD = new Color(0x161D31);
    public static final Color CARD_RAISED = new Color(0x1E2742);
    public static final Color INPUT = new Color(0x10162A);
    public static final Color BORDER = new Color(0x283252);
    public static final Color TEXT = new Color(0xE8ECF8);
    public static final Color TEXT_MUTED = new Color(0x95A0BE);
    public static final Color TEXT_DIM = new Color(0x5D6788);
    public static final Color ACCENT = new Color(0x5B7CFA);
    public static final Color PURPLE = new Color(0x8B5CF6);
    public static final Color CYAN = new Color(0x22D3EE);
    public static final Color SUCCESS = new Color(0x34D399);
    public static final Color WARNING = new Color(0xFBBF24);
    public static final Color ORANGE = new Color(0xFB923C);
    public static final Color DANGER = new Color(0xF87171);
    public static final Color SELECTION = new Color(0x2A3A68);
    public static final Color ROW_ALT = new Color(0x131A2C);
    public static final Color COMPUTED_CELL = new Color(0x182241);

    private static final List<String> PREFERRED_FONTS = Arrays.asList(
            "Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Roboto", "Noto Sans", "DejaVu Sans");
    private static String fontFamily;

    private Theme() {
    }

    /** Application font in the best available family. */
    public static Font font(int style, float size) {
        if (fontFamily == null) {
            List<String> available = Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
            fontFamily = PREFERRED_FONTS.stream().filter(available::contains).findFirst().orElse(Font.SANS_SERIF);
        }
        return new Font(fontFamily, style, Math.round(size)).deriveFont(size);
    }

    public static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    public static Color gradeColor(Grade grade) {
        if (grade == null) {
            return TEXT_DIM;
        }
        return switch (grade) {
            case O -> SUCCESS;
            case A_PLUS -> CYAN;
            case A -> ACCENT;
            case B_PLUS -> PURPLE;
            case B -> WARNING;
            case C -> ORANGE;
            case F -> DANGER;
        };
    }

    public static Color statusColor(GoalStatus status) {
        if (status == null) {
            return TEXT_MUTED;
        }
        return switch (status) {
            case ACHIEVABLE -> CYAN;
            case ALREADY_ACHIEVED -> SUCCESS;
            case NOT_ACHIEVABLE -> DANGER;
            case MORE_INFO_REQUIRED -> WARNING;
        };
    }

    public static void antialias(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    /** Installs the dark look for every Swing component, including dialogs and file choosers. */
    public static void install() {
        try {
            MetalLookAndFeel.setCurrentTheme(new DarkMetalTheme());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception e) {
            System.err.println("Could not apply the dark theme: " + e.getMessage());
        }

        Font base = font(Font.PLAIN, 14);
        UIManager.put("Panel.background", CARD);
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("OptionPane.border", new EmptyBorder(18, 20, 14, 20));
        UIManager.put("OptionPane.messageFont", base);
        UIManager.put("OptionPane.buttonFont", font(Font.BOLD, 13));
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", base);
        UIManager.put("Button.background", CARD_RAISED);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("Button.select", SELECTION);
        UIManager.put("Button.focus", withAlpha(ACCENT, 0));
        UIManager.put("Button.font", font(Font.BOLD, 13));
        UIManager.put("Button.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(7, 16, 7, 16)));
        UIManager.put("ToolTip.background", CARD_RAISED);
        UIManager.put("ToolTip.foreground", TEXT);
        UIManager.put("ToolTip.font", font(Font.PLAIN, 13));
        UIManager.put("ToolTip.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(6, 10, 6, 10)));
        UIManager.put("TextField.background", INPUT);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", TEXT);
        UIManager.put("TextField.selectionBackground", ACCENT);
        UIManager.put("TextField.selectionForeground", Color.WHITE);
        UIManager.put("TextField.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(5, 8, 5, 8)));
        UIManager.put("List.background", CARD_RAISED);
        UIManager.put("List.foreground", TEXT);
        UIManager.put("List.selectionBackground", SELECTION);
        UIManager.put("List.selectionForeground", TEXT);
        UIManager.put("ComboBox.background", INPUT);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("ComboBox.selectionBackground", SELECTION);
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("CheckBox.icon", new CheckIcon());
        UIManager.put("CheckBox.background", CARD);
        UIManager.put("CheckBox.foreground", TEXT);
        UIManager.put("ScrollPane.background", CARD);
        UIManager.put("Viewport.background", CARD);
        UIManager.put("Table.background", CARD);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("TableHeader.background", CARD_RAISED);
        UIManager.put("TableHeader.foreground", TEXT_MUTED);
        UIManager.put("Separator.foreground", BORDER);
        UIManager.put("Separator.background", CARD);

        ToolTipManager.sharedInstance().setInitialDelay(350);
        ToolTipManager.sharedInstance().setDismissDelay(12000);
    }

    /** Dark colour scheme for Swing's built-in Metal look and feel. */
    private static final class DarkMetalTheme extends DefaultMetalTheme {

        private static ColorUIResource res(Color c) {
            return new ColorUIResource(c);
        }

        @Override
        public String getName() {
            return "Grade Goal Dark";
        }

        @Override
        protected ColorUIResource getPrimary1() {
            return res(ACCENT);
        }

        @Override
        protected ColorUIResource getPrimary2() {
            return res(ACCENT);
        }

        @Override
        protected ColorUIResource getPrimary3() {
            return res(SELECTION);
        }

        @Override
        protected ColorUIResource getSecondary1() {
            return res(BORDER);
        }

        @Override
        protected ColorUIResource getSecondary2() {
            return res(CARD_RAISED);
        }

        @Override
        protected ColorUIResource getSecondary3() {
            return res(CARD);
        }

        @Override
        protected ColorUIResource getWhite() {
            return res(INPUT);
        }

        @Override
        protected ColorUIResource getBlack() {
            return res(TEXT);
        }

        @Override
        public FontUIResource getControlTextFont() {
            return new FontUIResource(font(Font.PLAIN, 14));
        }

        @Override
        public FontUIResource getSystemTextFont() {
            return new FontUIResource(font(Font.PLAIN, 14));
        }

        @Override
        public FontUIResource getUserTextFont() {
            return new FontUIResource(font(Font.PLAIN, 14));
        }

        @Override
        public FontUIResource getMenuTextFont() {
            return new FontUIResource(font(Font.PLAIN, 14));
        }

        @Override
        public FontUIResource getWindowTitleFont() {
            return new FontUIResource(font(Font.BOLD, 14));
        }

        @Override
        public FontUIResource getSubTextFont() {
            return new FontUIResource(font(Font.PLAIN, 12));
        }
    }
}
