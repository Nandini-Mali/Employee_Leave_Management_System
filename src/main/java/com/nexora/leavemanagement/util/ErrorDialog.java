
package com.nexora.leavemanagement.util;

import javax.swing.*;
import java.awt.*;

public class ErrorDialog {

    public static void showError(
            Component parent, String message) {

        Object[] options = {"Retry", "Close"};

        int choice = JOptionPane.showOptionDialog(
                parent,
                message,
                "Operation Error",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.ERROR_MESSAGE,
                null,
                options,
                options[1]
        );

        if (choice == 0) {

            JOptionPane.showMessageDialog(
                    parent,
                    "Please try the operation again.",
                    "Retry",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    public static void showMessage(
            Component parent, String message) {

        JOptionPane.showMessageDialog(
                parent,
                message,
                "Employee Leave Management System",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
