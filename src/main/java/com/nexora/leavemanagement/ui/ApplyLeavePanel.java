package com.nexora.leavemanagement.ui;

import com.nexora.leavemanagement.model.LeaveRequest;
import com.nexora.leavemanagement.model.LeaveType;
import com.nexora.leavemanagement.service.LeaveService;
import com.nexora.leavemanagement.util.ErrorDialog;
import com.nexora.leavemanagement.util.InputValidator;
import com.nexora.leavemanagement.util.LoadingHelper;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.concurrent.ExecutionException;

public class ApplyLeavePanel extends JPanel {

    private final LeaveService service = new LeaveService();

    private final Color BLACK = Color.BLACK;
    private final Color WHITE = Color.WHITE;
    private final Color GREY = new Color(240, 240, 240);
    private final Color BORDER = new Color(180, 180, 180);
    private final Color RED = new Color(190, 0, 0);

    private final Border normalBorder =
            BorderFactory.createLineBorder(BORDER);

    private final Border errorBorder =
            BorderFactory.createLineBorder(RED, 2);

    private final JTextField nameField = new JTextField(20);
    private final JComboBox<LeaveType> typeBox =
            new JComboBox<>();

    private final JTextField startField = new JTextField(20);
    private final JTextField endField = new JTextField(20);

    private final JTextArea reasonArea = new JTextArea(5, 20);
    private final JScrollPane reasonScroll =
            new JScrollPane(reasonArea);

    private final JButton submitButton =
            new JButton("Apply Leave");

    private final JLabel nameError = new JLabel(" ");
    private final JLabel typeError = new JLabel(" ");
    private final JLabel startError = new JLabel(" ");
    private final JLabel endError = new JLabel(" ");
    private final JLabel reasonError = new JLabel(" ");

    private final JLabel characterCount =
            new JLabel("0 / 500 characters");

    private JComponent firstInvalidField;

    private static final int MAX_REASON_LENGTH = 500;

    public ApplyLeavePanel(String employeeName) {

        setLayout(new BorderLayout());
        setBackground(GREY);

        createForm(employeeName);
        configureAccessibility();

        submitButton.addActionListener(e -> submitLeave());
    }

    private void createForm(String employeeName) {

        JPanel form = new JPanel(new GridBagLayout());

        form.setBackground(WHITE);

        form.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                25, 35, 25, 35)));

        GridBagConstraints c = new GridBagConstraints();

        c.insets = new Insets(7, 10, 7, 10);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel heading = new JLabel(
                "APPLY FOR LEAVE",
                SwingConstants.CENTER);

        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(BLACK);

        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.weightx = 1;

        form.add(heading, c);

        // Employee name

        nameField.setText(
                InputValidator.sanitize(employeeName));

        nameField.setEditable(false);
        nameField.setBackground(GREY);

        styleField(nameField);

        // Leave type

        typeBox.addItem(null);

        for (LeaveType type : LeaveType.values()) {
            typeBox.addItem(type);
        }

        typeBox.setSelectedIndex(0);
        typeBox.setFont(new Font("Arial", Font.PLAIN, 14));
        typeBox.setBackground(WHITE);
        typeBox.setPreferredSize(new Dimension(300, 38));
        typeBox.setBorder(normalBorder);

        typeBox.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean selected,
                    boolean focused) {

                super.getListCellRendererComponent(
                        list, value, index, selected, focused);

                if (value == null) {
                    setText("Select Leave Type");
                } else {
                    setText(value.toString().replace("_", " "));
                }

                return this;
            }
        });

        // Date fields

        styleField(startField);
        styleField(endField);

        startField.setToolTipText(
                "Enter start date in YYYY-MM-DD format");

        endField.setToolTipText(
                "Enter end date in YYYY-MM-DD format");

        // Reason

        reasonArea.setFont(new Font("Arial", Font.PLAIN, 14));
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);
        reasonArea.setBackground(WHITE);

        reasonArea.setBorder(
                BorderFactory.createEmptyBorder(8, 8, 8, 8));

        reasonScroll.setPreferredSize(
                new Dimension(300, 110));

        reasonScroll.setBorder(normalBorder);

        ((AbstractDocument) reasonArea.getDocument())
                .setDocumentFilter(new DocumentFilter() {

            @Override
            public void insertString(
                    FilterBypass fb,
                    int offset,
                    String text,
                    AttributeSet attributes)
                    throws BadLocationException {

                if (text == null) {
                    return;
                }

                if (fb.getDocument().getLength()
                        + text.length() <= MAX_REASON_LENGTH) {

                    super.insertString(
                            fb, offset, text, attributes);
                }
            }

            @Override
            public void replace(
                    FilterBypass fb,
                    int offset,
                    int length,
                    String text,
                    AttributeSet attributes)
                    throws BadLocationException {

                if (text == null) {
                    text = "";
                }

                int newLength =
                        fb.getDocument().getLength()
                                - length + text.length();

                if (newLength <= MAX_REASON_LENGTH) {

                    super.replace(
                            fb, offset, length, text, attributes);
                }
            }
        });

        reasonArea.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

            private void updateCount() {

                characterCount.setText(
                        reasonArea.getText().length()
                                + " / 500 characters");
            }

            @Override
            public void insertUpdate(
                    javax.swing.event.DocumentEvent e) {
                updateCount();
            }

            @Override
            public void removeUpdate(
                    javax.swing.event.DocumentEvent e) {
                updateCount();
            }

            @Override
            public void changedUpdate(
                    javax.swing.event.DocumentEvent e) {
                updateCount();
            }
        });

        // Form rows

        c.gridwidth = 1;

        addRow(form, c, 1, "Employee Name:", nameField, 'N');
        addRow(form, c, 2, "Leave Type:", typeBox, 'T');
        addRow(form, c, 3, "Start Date:", startField, 'S');
        addRow(form, c, 4, "End Date:", endField, 'E');
        addRow(form, c, 5, "Reason:", reasonScroll, 'R');

        addErrorRow(form, c, 6, nameError);
        addErrorRow(form, c, 7, typeError);
        addErrorRow(form, c, 8, startError);
        addErrorRow(form, c, 9, endError);
        addErrorRow(form, c, 10, reasonError);

        characterCount.setForeground(Color.DARK_GRAY);

        c.gridx = 1;
        c.gridy = 11;

        form.add(characterCount, c);

        submitButton.setFont(
               new Font("Arial", Font.BOLD, 14));

        submitButton.setMnemonic('A');
        submitButton.setBackground(BLACK);
        submitButton.setForeground(Color.DARK_GRAY);
        submitButton.setPreferredSize(
                new Dimension(170, 42));

        submitButton.setToolTipText(
                "Submit your leave application");

        c.gridx = 1;
        c.gridy = 12;

        form.add(submitButton, c);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(GREY);
        center.add(form);

        JScrollPane pageScroll = new JScrollPane(center);

        pageScroll.setBorder(null);

        pageScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        pageScroll.getVerticalScrollBar()
                .setUnitIncrement(15);

        add(pageScroll, BorderLayout.CENTER);
    }

    private void styleField(JTextField field) {

        field.setPreferredSize(new Dimension(300, 38));
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBackground(WHITE);
        field.setBorder(normalBorder);
    }

    private void addRow(
            JPanel panel,
            GridBagConstraints c,
            int row,
            String text,
            Component component,
            char mnemonic) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setDisplayedMnemonic(mnemonic);
        label.setLabelFor(component);

        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;

        panel.add(label, c);

        c.gridx = 1;
        c.weightx = 1;

        panel.add(component, c);
    }

    private void addErrorRow(
            JPanel panel,
            GridBagConstraints c,
            int row,
            JLabel label) {

        label.setForeground(RED);
        label.setFont(new Font("Arial", Font.PLAIN, 12));

        c.gridx = 1;
        c.gridy = row;

        panel.add(label, c);
    }

    private void configureAccessibility() {

        nameField.getAccessibleContext()
                .setAccessibleName("Employee name");

        typeBox.getAccessibleContext()
                .setAccessibleName("Leave type selection");

        startField.getAccessibleContext()
                .setAccessibleName("Leave start date");

        endField.getAccessibleContext()
                .setAccessibleName("Leave end date");

        reasonArea.getAccessibleContext()
                .setAccessibleName("Leave reason");

        submitButton.getAccessibleContext()
                .setAccessibleName("Apply leave button");

        reasonArea.setToolTipText(
                "Enter your reason, maximum 500 characters");

        typeBox.setToolTipText(
                "Select your leave category");
    }

    private void showFieldError(
            JComponent field,
            JLabel errorLabel,
            String message) {

        field.setBorder(errorBorder);
        errorLabel.setText(message);

        if (firstInvalidField == null) {
            firstInvalidField = field;
        }
    }

    private void clearErrors() {

        nameField.setBorder(normalBorder);
        typeBox.setBorder(normalBorder);
        startField.setBorder(normalBorder);
        endField.setBorder(normalBorder);
        reasonScroll.setBorder(normalBorder);

        nameError.setText(" ");
        typeError.setText(" ");
        startError.setText(" ");
        endError.setText(" ");
        reasonError.setText(" ");

        firstInvalidField = null;
    }

    private boolean validateForm() {

        clearErrors();

        boolean valid = true;

        String name =
                InputValidator.sanitize(nameField.getText());

        String reason =
                InputValidator.sanitize(reasonArea.getText());

        if (!InputValidator.isValidName(name)) {

            showFieldError(
                    nameField,
                    nameError,
                    "Enter a valid employee name.");

            valid = false;
        }

        if (typeBox.getSelectedItem() == null) {

            showFieldError(
                    typeBox,
                    typeError,
                    "Please select leave type.");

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

        if (startDate != null
                && endDate != null
                && endDate.isBefore(startDate)) {

            showFieldError(
                    endField,
                    endError,
                    "End date cannot be before start date.");

            valid = false;
        }

        if (reason.isBlank()) {

            showFieldError(
                    reasonScroll,
                    reasonError,
                    "Leave reason is required.");

            valid = false;
        }

        if (!valid && firstInvalidField != null) {
            firstInvalidField.requestFocusInWindow();
        }

        return valid;
    }

    private void submitLeave() {

        if (!validateForm()) {
            return;
        }

        String name =
                InputValidator.sanitize(nameField.getText());

        String reason =
                InputValidator.sanitize(reasonArea.getText());

        LeaveType type =
                (LeaveType) typeBox.getSelectedItem();

        LocalDate startDate =
                LocalDate.parse(startField.getText().trim());

        LocalDate endDate =
                LocalDate.parse(endField.getText().trim());

        LeaveRequest leave = new LeaveRequest(
                name, type, startDate, endDate, reason);

        submitButton.setEnabled(false);

        Window window =
                SwingUtilities.getWindowAncestor(this);

        LoadingHelper loading =
                new LoadingHelper(
                        window,
                        "Submitting leave request...");

        SwingWorker<Boolean, Void> worker =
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
                                "Leave application submitted successfully.");

                        clearForm();

                    } else {

                        ErrorDialog.showError(
                                ApplyLeavePanel.this,
                                "Leave request could not be submitted.");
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
                                    : "Unable to submit leave request. Please try again.";

                    ErrorDialog.showRetryDialog(
                            ApplyLeavePanel.this,
                            message,
                            () -> submitLeave());
                }
            }
        };

        loading.show();
        worker.execute();
    }

    private void clearForm() {

        typeBox.setSelectedIndex(0);
        startField.setText("");
        endField.setText("");
        reasonArea.setText("");

        clearErrors();

        startField.requestFocusInWindow();
    }
}