package com.gradegoal.main;

import com.gradegoal.service.AcademicDataStore;
import com.gradegoal.service.FileStorageService;
import com.gradegoal.view.MainFrame;
import com.gradegoal.view.Theme;

import javax.swing.SwingUtilities;

/**
 * Entry point of Grade Goal – Student Academic Goal Planning System.
 */
public class Main {

    public static void main(String[] args) {
        // Smooth text rendering on all platforms.
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // All Swing work must happen on the Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            MainFrame frame = new MainFrame(new AcademicDataStore(), new FileStorageService());
            frame.setVisible(true);
        });
    }
}
