package com.sgms;

import com.sgms.ui.LoginWindow;
import com.sgms.utils.Theme;

import javax.swing.*;

/**
 * Entry point for the Student Grade Management System.
 *
 * How to run:
 *  1. Import into any Java IDE (IntelliJ / Eclipse / NetBeans)
 *  2. Add mysql-connector-j-8.x.x.jar to classpath
 *  3. Run database_schema.sql then add_users_table.sql in MySQL Workbench
 *  4. Update DB credentials in DatabaseConnection.java
 *  5. Run this class  →  LoginWindow opens first
 *
 * Default credentials:
 *   admin   / admin123
 *   teacher / teach123
 *   staff   / staff123
 */
public class Main {
    public static void main(String[] args) {
        // Use cross-platform L&F as base so our custom painting works everywhere
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Global dark-theme defaults
        UIManager.put("Panel.background",            Theme.BG_DARK);
        UIManager.put("OptionPane.background",       Theme.BG_PANEL);
        UIManager.put("OptionPane.messageForeground",Theme.TEXT_PRIMARY);
        UIManager.put("Button.background",           Theme.BG_PANEL);
        UIManager.put("Button.foreground",           Theme.TEXT_PRIMARY);
        UIManager.put("ComboBox.background",         new java.awt.Color(30,40,75));
        UIManager.put("ComboBox.foreground",         Theme.TEXT_PRIMARY);
        UIManager.put("List.background",             new java.awt.Color(20,28,60));
        UIManager.put("List.foreground",             Theme.TEXT_PRIMARY);
        UIManager.put("ScrollBar.thumb",             Theme.BORDER);
        UIManager.put("ScrollBar.track",             Theme.BG_DARK);
        UIManager.put("SplitPane.background",        Theme.BG_DARK);
        UIManager.put("TabbedPane.selected",         Theme.BG_PANEL);
        UIManager.put("TabbedPane.background",       Theme.BG_DARK);
        UIManager.put("TabbedPane.foreground",       Theme.TEXT_PRIMARY);
        UIManager.put("TabbedPane.contentAreaColor", Theme.BG_DARK);

        // ── Open Login screen first ───────────────────────────
        SwingUtilities.invokeLater(() -> {
            LoginWindow login = new LoginWindow();
            login.setVisible(true);
        });
    }
}
