package com.nexora.leavemanagement.ui;

import com.nexora.leavemanagement.model.LeaveRequest;
import com.nexora.leavemanagement.model.LeaveType;
import com.nexora.leavemanagement.service.LeaveService;
import com.nexora.leavemanagement.util.ErrorDialog;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

public class ApplyLeavePanel extends JPanel {

    private final JTextField nameField =
            new JTextField(20);

    private final JComboBox<LeaveType> typeBox =
            new JComboBox<>(LeaveType.values());

    private final JTextField startField =
            new JTextField(20);

    private final JTextField endField =
            new JTextField(20);

    private final JTextArea reasonArea =
            new JTextArea(4, 20);

    private final JButton submitButton =
            new JButton("Apply Leave");

    private final JLabel loadingLabel =
            new JLabel(" ");

    private final LeaveService service =
            new LeaveService();

    public ApplyLeavePanel(String employeeName) {

        setLayout(new BorderLayout());

        JPanel form =
                new JPanel(new GridLayout(6, 2, 10, 10));

        form.setBorder(
                BorderFactory.createEmptyBorder(
                        30, 40, 30, 40));

        nameField.setText(employeeName);
        nameField.setEditable(false);

        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);

        form.add(new JLabel("Employee Name:"));
        form.add(nameField);

        form.add(new JLabel("Leave Type:"));
        form.add(typeBox);

        form.add(new JLabel("Start Date (YYYY-MM-DD):"));
        form.add(startField);

        form.add(new JLabel("End Date (YYYY-MM-DD):"));
        form.add(endField);

        form.add(new JLabel("Reason:"));
        form.add(new JScrollPane(reasonArea));

        form.add(loadingLabel);
        form.add(submitButton);

        add(form, BorderLayout.NORTH);

        submitButton.addActionListener(
                e -> submitLeave());
    }

    private void submitLeave() {

        LeaveRequest leave;

        try {
            LocalDate start =
                    LocalDate.parse(
                            startField.getText().trim());

            LocalDate end =
                    LocalDate.parse(
                            endField.getText().trim());

            leave = new LeaveRequest(
                    nameField.getText(),
                    (LeaveType) typeBox.getSelectedItem(),
                    start,
                    end,
                    reasonArea.getText());

        } catch (Exception e) {

            ErrorDialog.showError(
                    this,
                    "Enter valid dates in YYYY-MM-DD format.");

            return;
        }

        submitButton.setEnabled(false);
        loadingLabel.setText("Submitting...");

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground()
                    throws Exception {

                return service.applyLeave(leave);
            }

            @Override
            protected void done() {

                submitButton.setEnabled(true);
                loadingLabel.setText(" ");

                try {
                    if (get()) {

                        ErrorDialog.showMessage(
                                ApplyLeavePanel.this,
                                "Leave applied successfully!");

                        reasonArea.setText("");
                        startField.setText("");
                        endField.setText("");
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    ErrorDialog.showError(
                            ApplyLeavePanel.this,
                            "Operation interrupted.");

                } catch (ExecutionException e) {

                    Throwable cause = e.getCause();

                    String message =
                            cause instanceof IllegalArgumentException
                                    ? cause.getMessage()
                                    : "Unable to apply leave.";

                    ErrorDialog.showError(
                            ApplyLeavePanel.this,
                            message);
                }
            }

        }.execute();
    }
}
