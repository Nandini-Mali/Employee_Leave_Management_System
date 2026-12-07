
package com.nexora.leavemanagement.ui;

import com.nexora.leavemanagement.model.LeaveRequest;
import com.nexora.leavemanagement.model.LeaveType;
import com.nexora.leavemanagement.service.LeaveService;
import com.nexora.leavemanagement.util.ErrorDialog;
import com.nexora.leavemanagement.util.InputValidator;
import com.nexora.leavemanagement.util.LoadingHelper;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.concurrent.ExecutionException;

public class ApplyLeavePanel extends JPanel {

    private final Color NAVY = new Color(0, 31, 84);
    private final Color DARK_TEXT = new Color(20, 35, 60);
    private final Color WHITE = Color.WHITE;
    private final Color LIGHT_BG = new Color(245, 248, 252);
    private final Color BORDER = new Color(205, 215, 230);

    private final JTextField nameField = new JTextField(20);

    private final JComboBox<LeaveType> typeBox =
            new JComboBox<>(LeaveType.values());

    private final JTextField startField = new JTextField(20);
    private final JTextField endField = new JTextField(20);

    private final JTextArea reasonArea = new JTextArea(5, 20);

    private final JButton submitButton = new JButton("Apply Leave");

    private final JLabel nameError = new JLabel(" ");
    private final JLabel startError = new JLabel(" ");
    private final JLabel endError = new JLabel(" ");
    private final JLabel reasonError = new JLabel(" ");

    private final LeaveService service = new LeaveService();

    private final Border normalBorder =
            BorderFactory.createLineBorder(BORDER, 1);

    private final Border errorBorder =
            BorderFactory.createLineBorder(Color.RED, 2);

    public ApplyLeavePanel(String employeeName) {

        setLayout(new BorderLayout());
        setBackground(LIGHT_BG);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(WHITE);

        form.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                25, 40, 25, 40)));

        GridBagConstraints c = new GridBagConstraints();

        c.insets = new Insets(9, 10, 9, 10);
        c.fill = GridBagConstraints.HORIZONTAL;

        // Heading
        JLabel heading = new JLabel(
                "Apply For Leave",
                SwingConstants.CENTER);

        heading.setFont(new Font("Arial", Font.BOLD, 23));
        heading.setForeground(NAVY);

        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.weightx = 1;

        form.add(heading, c);

        // Space below heading
        c.gridy = 1;
        form.add(Box.createVerticalStrut(15), c);

        // Employee Name
        nameField.setText(employeeName);
        nameField.setEditable(false);

        // Text Field Styling
        styleField(nameField);
        styleField(startField);
        styleField(endField);

        // ComboBox Styling
        typeBox.setPreferredSize(new Dimension(300, 38));
        typeBox.setFont(new Font("Arial", Font.PLAIN, 14));
        typeBox.setForeground(DARK_TEXT);
        typeBox.setBackground(WHITE);
        typeBox.setBorder(normalBorder);

        // Reason Styling
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);
        reasonArea.setFont(new Font("Arial", Font.PLAIN, 14));
        reasonArea.setForeground(DARK_TEXT);
        reasonArea.setBackground(WHITE);

        reasonArea.setBorder(
                BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JScrollPane reasonScroll = new JScrollPane(reasonArea);

        reasonScroll.setPreferredSize(
                new Dimension(300, 100));

        reasonScroll.setBorder(normalBorder);
        reasonScroll.getViewport().setBackground(WHITE);

        // Form Rows
        c.gridwidth = 1;

        addRow(form, c, 2, "Employee Name:", nameField);
        addRow(form, c, 3, "Leave Type:", typeBox);
        addRow(form, c, 4, "Start Date (YYYY-MM-DD):", startField);
        addRow(form, c, 5, "End Date (YYYY-MM-DD):", endField);
        addRow(form, c, 6, "Reason:", reasonScroll);

        // Error Labels
        addErrorRow(form, c, 7, nameError);
        addErrorRow(form, c, 8, startError);
        addErrorRow(form, c, 9, endError);
        addErrorRow(form, c, 10, reasonError);

        // Submit Button
        submitButton.setMnemonic('A');
        submitButton.setToolTipText(
                "Submit your leave request");

        submitButton.setPreferredSize(
                new Dimension(160, 42));

        submitButton.setFont(
                new Font("Arial", Font.BOLD, 15));

        submitButton.setBackground(NAVY);
        submitButton.setForeground(WHITE);

        submitButton.setOpaque(true);
        submitButton.setContentAreaFilled(true);
        submitButton.setBorderPainted(false);
        submitButton.setFocusPainted(false);

        submitButton.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        c.gridx = 1;
        c.gridy = 11;
        c.weightx = 1;
        c.insets = new Insets(18, 10, 5, 10);

        form.add(submitButton, c);

        // Center Form
        JPanel centerPanel = new JPanel(
                new GridBagLayout());

        centerPanel.setBackground(LIGHT_BG);

        centerPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 20, 20, 20));

        centerPanel.add(form);

        add(centerPanel, BorderLayout.CENTER);

        // Submit Event
        submitButton.addActionListener(
                e -> submitLeave());

        // Accessibility
        nameField.getAccessibleContext()
                .setAccessibleName("Employee name");

        typeBox.getAccessibleContext()
                .setAccessibleName("Leave type");

        startField.getAccessibleContext()
                .setAccessibleName("Leave start date");

        endField.getAccessibleContext()
                .setAccessibleName("Leave end date");

        reasonArea.getAccessibleContext()
                .setAccessibleName("Leave reason");
    }

    private void styleField(JTextField field) {

        field.setPreferredSize(
                new Dimension(300, 38));

        field.setFont(
                new Font("Arial", Font.PLAIN, 14));

        field.setForeground(DARK_TEXT);
        field.setBackground(WHITE);

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        normalBorder,
                        BorderFactory.createEmptyBorder(
                                4, 8, 4, 8)));
    }

    private void addRow(
            JPanel panel,
            GridBagConstraints c,
            int row,
            String label,
            Component component) {

        c.gridy = row;
        c.gridx = 0;
        c.weightx = 0;

        JLabel fieldLabel = new JLabel(label);

        fieldLabel.setFont(
                new Font("Arial", Font.BOLD, 15));

        fieldLabel.setForeground(DARK_TEXT);

        fieldLabel.setLabelFor(component);

        panel.add(fieldLabel, c);

        c.gridx = 1;
        c.weightx = 1;

        panel.add(component, c);
    }

    private void addErrorRow(
            JPanel panel,
            GridBagConstraints c,
            int row,
            JLabel errorLabel) {

        errorLabel.setForeground(Color.RED);

        errorLabel.setFont(
                new Font("Arial", Font.PLAIN, 12));

        c.gridx = 1;
        c.gridy = row;

        panel.add(errorLabel, c);
    }

    private void submitLeave() {

        clearErrors();

        String name = InputValidator.sanitize(
                nameField.getText());

        String reason = InputValidator.sanitize(
                reasonArea.getText());

        boolean valid = true;

        if (!InputValidator.isValidName(name)) {

            showFieldError(
                    nameField,
                    nameError,
                    "Invalid employee name.");

            valid = false;
        }

        LocalDate startDate = null;
        LocalDate endDate = null;

        try {

            startDate = LocalDate.parse(
                    startField.getText().trim());

        } catch (DateTimeParseException e) {

            showFieldError(
                    startField,
                    startError,
                    "Enter date as YYYY-MM-DD.");

            valid = false;
        }

        try {

            endDate = LocalDate.parse(
                    endField.getText().trim());

        } catch (DateTimeParseException e) {

            showFieldError(
                    endField,
                    endError,
                    "Enter date as YYYY-MM-DD.");

            valid = false;
        }

        if (startDate != null
                && startDate.isBefore(LocalDate.now())) {

            showFieldError(
                    startField,
                    startError,
                    "Past dates are not allowed.");

            valid = false;
        }

        if (startDate != null && endDate != null
                && endDate.isBefore(startDate)) {

            showFieldError(
                    endField,
                    endError,
                    "End date cannot be before start date.");

            valid = false;
        }

        if (reason.isBlank()) {

            showFieldError(
                    reasonArea,
                    reasonError,
                    "Reason is required.");

            valid = false;

        } else if (reason.length() > 500) {

            showFieldError(
                    reasonArea,
                    reasonError,
                    "Maximum 500 characters allowed.");

            valid = false;
        }

        if (!valid) {
            return;
        }

        LeaveRequest leave = new LeaveRequest(
                name,
                (LeaveType) typeBox.getSelectedItem(),
                startDate,
                endDate,
                reason);

        submitButton.setEnabled(false);

        Window window =
                SwingUtilities.getWindowAncestor(this);

        LoadingHelper loading =
                new LoadingHelper(
                        window,
                        "Submitting leave request...");

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground()
                    throws Exception {

                return service.applyLeave(leave);
            }

            @Override
            protected void done() {

                loading.hide();
                submitButton.setEnabled(true);

                try {

                    if (get()) {

                        ErrorDialog.showMessage(
                                ApplyLeavePanel.this,
                                "Leave applied successfully.");

                        startField.setText("");
                        endField.setText("");
                        reasonArea.setText("");

                    } else {

                        ErrorDialog.showError(
                                ApplyLeavePanel.this,
                                "Leave request was not submitted.");
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                } catch (ExecutionException e) {

                    Throwable cause = e.getCause();

                    ErrorDialog.showError(
                            ApplyLeavePanel.this,
                            cause instanceof IllegalArgumentException
                                    ? cause.getMessage()
                                    : "Unable to submit leave request.");
                }
            }

        }.execute();

        loading.show();
    }

    private void showFieldError(
            JComponent field,
            JLabel errorLabel,
            String message) {

        field.setBorder(errorBorder);
        errorLabel.setText(message);

        if (field.isEnabled()) {
            field.requestFocusInWindow();
        }
    }

    private void clearErrors() {

        nameField.setBorder(normalBorder);
        startField.setBorder(normalBorder);
        endField.setBorder(normalBorder);

        reasonArea.setBorder(
                BorderFactory.createEmptyBorder(
                        8, 8, 8, 8));

        nameError.setText(" ");
        startError.setText(" ");
        endError.setText(" ");
        reasonError.setText(" ");
    }
}
