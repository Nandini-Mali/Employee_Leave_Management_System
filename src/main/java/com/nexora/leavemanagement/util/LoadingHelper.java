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

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 20, 20, 20));

        JLabel label = new JLabel(
                message,
                SwingConstants.CENTER);

        JProgressBar progressBar = new JProgressBar();

        progressBar.setIndeterminate(true);

        panel.add(label, BorderLayout.NORTH);
        panel.add(progressBar, BorderLayout.CENTER);

        dialog.setContentPane(panel);
        dialog.setSize(300, 120);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(parent);
    }

    public void show() {
        dialog.setVisible(true);
    }

    public void hide() {
        dialog.setVisible(false);
        dialog.dispose();
    }
}