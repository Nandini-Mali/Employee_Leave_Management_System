package com.nexora.leavemanagement;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.nexora.leavemanagement.database.DatabaseInitializer;
import com.nexora.leavemanagement.ui.LoginFrame;

public class Main {

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            DatabaseInitializer.initializeDatabase();
        } catch (RuntimeException e) {
            e.printStackTrace();
            return;
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }
}
