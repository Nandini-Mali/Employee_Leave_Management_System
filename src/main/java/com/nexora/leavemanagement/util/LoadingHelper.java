package com.nexora.leavemanagement.util;

import javax.swing.*;
import java.awt.*;

public class LoadingHelper {

    private final JDialog dialog;

    public LoadingHelper(Window parent, String message) {

        dialog = new JDialog(
                parent,
                "Please Wait",
                Dialog.ModalityType.MODELESS);

        JPanel panel = new JPanel(new BorderLayout(12, 12));

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                Color.GRAY),
                        BorderFactory.createEmptyBorder(
                                20, 25, 20, 25)));

        JLabel label = new JLabel(
                message,
                SwingConstants.CENTER);

        label.setFont(
                new Font("Arial", Font.BOLD, 14));

        label.setForeground(Color.BLACK);

        JProgressBar progressBar = new JProgressBar();

        progressBar.setIndeterminate(true);

        progressBar.getAccessibleContext()
                .setAccessibleName("Loading progress");

        label.getAccessibleContext()
                .setAccessibleName(message);

        panel.add(label, BorderLayout.NORTH);
        panel.add(progressBar, BorderLayout.CENTER);

        dialog.setContentPane(panel);

        dialog.setSize(330, 130);
        dialog.setResizable(false);

        dialog.setDefaultCloseOperation(
                JDialog.DO_NOTHING_ON_CLOSE);

        dialog.setLocationRelativeTo(parent);
    }

    public void show() {

        if (!dialog.isDisplayable()) {
            dialog.setLocationRelativeTo(dialog.getOwner());
        }

        dialog.setVisible(true);
    }

    public void hide() {

        if (dialog.isDisplayable()) {
            dialog.setVisible(false);
            dialog.dispose();
        }
    }
}