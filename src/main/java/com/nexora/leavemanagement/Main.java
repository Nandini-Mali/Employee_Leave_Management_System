package com.nexora.leavemanagement;

import javax.swing.JOptionPane;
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
            JOptionPane.showMessageDialog(
                    null,
                    "Unable to apply application theme.",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE);
        }

        try {
            DatabaseInitializer.initializeDatabase();

        } catch (RuntimeException e) {

            JOptionPane.showMessageDialog(
                    null,
                    "Database connection failed.\n"
                            + "Please check the database configuration and try again.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);

            return;
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }
}