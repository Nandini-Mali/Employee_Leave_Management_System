package com.nexora.leavemanagement.util;

import javax.swing.*;
import java.awt.*;

public class LoadingHelper {

    private final JDialog dialog;

    public LoadingHelper(Window parent, String message) {

        dialog = new JDialog(
                parent,
                "Please Wait",
                Dialog.ModalityType.MODELESS
        );

        JLabel label = new JLabel(
                message,
                SwingConstants.CENTER
        );

        dialog.add(label);
        dialog.setSize(250, 100);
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
