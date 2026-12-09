package com.nexora.leavemanagement.util;

import javax.swing.*;
import java.awt.*;

public final class ErrorDialog {

    private ErrorDialog() {
    }

    public static void showError(
            Component parent, String message) {

        JOptionPane.showMessageDialog(
                parent,
                message,
                "Operation Error",
                JOptionPane.ERROR_MESSAGE);
    }

    public static void showMessage(
            Component parent, String message) {

        JOptionPane.showMessageDialog(
                parent,
                message,
                "Employee Leave Management System",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean showRetryDialog(
            Component parent, String message) {

        Object[] options = {"Retry", "Close"};

        int result = JOptionPane.showOptionDialog(
                parent,
                message,
                "Operation Failed",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.ERROR_MESSAGE,
                null,
                options,
                options[0]);

        return result == 0;
    }

    public static void showRetryDialog(
            Component parent,
            String message,
            Runnable retryAction) {

        if (showRetryDialog(parent, message)
                && retryAction != null) {

            SwingUtilities.invokeLater(retryAction);
        }
    }
}