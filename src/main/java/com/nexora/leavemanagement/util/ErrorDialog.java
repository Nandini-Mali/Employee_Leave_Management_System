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
}
