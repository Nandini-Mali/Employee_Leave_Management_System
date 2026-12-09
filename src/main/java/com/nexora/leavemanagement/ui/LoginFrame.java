package com.nexora.leavemanagement.ui;

import com.nexora.leavemanagement.model.User;
import com.nexora.leavemanagement.service.AuthService;
import com.nexora.leavemanagement.util.ErrorDialog;
import com.nexora.leavemanagement.util.InputValidator;
import com.nexora.leavemanagement.util.LoadingHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

public class LoginFrame extends JFrame {

    private final JTextField usernameField =
            new JTextField(18);

    private final JPasswordField passwordField =
            new JPasswordField(18);

    private final JButton loginButton =
            new JButton("Login");

    private final JButton registerButton =
            new JButton("Register");

    private final AuthService authService =
            new AuthService();

    public LoginFrame() {

        setTitle("Employee Leave Management System");

        setSize(550, 410);

        setMinimumSize(new Dimension(480, 360));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        createUI();
    }

    private void createUI() {

        JPanel mainPanel =
                new JPanel(new BorderLayout(15, 25));

        mainPanel.setBackground(Color.WHITE);

        mainPanel.setBorder(
                new EmptyBorder(35, 35, 30, 35));

        JLabel title = new JLabel(
                "EMPLOYEE LEAVE MANAGEMENT SYSTEM",
                SwingConstants.CENTER);

        title.setFont(
                new Font("Arial", Font.BOLD, 20));

        title.setForeground(Color.BLACK);

        JPanel form = new JPanel(new GridBagLayout());

        form.setBackground(Color.WHITE);

        GridBagConstraints gbc =
                new GridBagConstraints();

        gbc.insets = new Insets(12, 8, 12, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel usernameLabel =
                new JLabel("Username:");

        JLabel passwordLabel =
                new JLabel("Password:");

        usernameLabel.setLabelFor(usernameField);
        passwordLabel.setLabelFor(passwordField);
        
        usernameLabel.setFont(
                new Font("Arial", Font.BOLD, 14));

        passwordLabel.setFont(
                new Font("Arial", Font.BOLD, 14));

        usernameField.setPreferredSize(
                new Dimension(280, 45));

        passwordField.setPreferredSize(
                new Dimension(280, 45));
        usernameField.setFont(
                new Font("Arial", Font.PLAIN, 14));

        passwordField.setFont(
                new Font("Arial", Font.PLAIN, 14));

        usernameField.setToolTipText(
                "Enter your registered username");

        passwordField.setToolTipText(
                "Enter your account password");

        usernameField.getAccessibleContext()
                .setAccessibleName("Username");

        passwordField.getAccessibleContext()
                .setAccessibleName("Password");

        gbc.gridx = 0;
        gbc.gridy = 0;

        form.add(usernameLabel, gbc);

        gbc.gridx = 1;

        form.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;

        form.add(passwordLabel, gbc);

        gbc.gridx = 1;

        form.add(passwordField, gbc);

        loginButton.setMnemonic('L');
        registerButton.setMnemonic('R');

        styleButton(loginButton);
        styleButton(registerButton);

        loginButton.setToolTipText(
                "Login to your account");

        registerButton.setToolTipText(
                "Create an employee account");

        JPanel buttons =
                new JPanel(new FlowLayout());

        buttons.setBackground(Color.WHITE);

        buttons.add(loginButton);
        buttons.add(registerButton);

        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(form, BorderLayout.CENTER);
        mainPanel.add(buttons, BorderLayout.SOUTH);

        add(mainPanel);

        loginButton.addActionListener(e -> login());

        registerButton.addActionListener(e -> register());

        getRootPane().setDefaultButton(loginButton);
    }

    private void styleButton(JButton button) {

        button.setFont(
                new Font("Arial", Font.BOLD, 13));

        button.setBackground(Color.BLACK);
        button.setForeground(Color.DARK_GRAY);

        button.setPreferredSize(
                new Dimension(120, 38));
    }

    private void login() {

        String username =
                InputValidator.sanitize(
                        usernameField.getText());

        char[] password =
                passwordField.getPassword();

        if (!InputValidator.isValidName(username)
                || password.length == 0) {

            ErrorDialog.showError(
                    this,
                    "Enter a valid username and password.");

            Arrays.fill(password, '\0');

            return;
        }

        setButtonsEnabled(false);

        LoadingHelper loading =
                new LoadingHelper(
                        this,
                        "Logging in...");

        SwingWorker<User, Void> worker =
                new SwingWorker<User, Void>() {

            @Override
            protected User doInBackground()
                    throws Exception {

                return authService.login(
                        username,
                        password);
            }

            @Override
            protected void done() {

                loading.hide();

                setButtonsEnabled(true);

                try {

                    User user = get();

                    DashboardFrame dashboard =
                            new DashboardFrame(user);

                    dashboard.setVisible(true);

                    dispose();

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    ErrorDialog.showError(
                            LoginFrame.this,
                            "Login operation interrupted.");

                } catch (ExecutionException e) {

                    Throwable cause = e.getCause();

                    ErrorDialog.showError(
                            LoginFrame.this,
                            cause instanceof IllegalArgumentException
                                    ? cause.getMessage()
                                    : "Login failed. Please try again.");

                } finally {

                    Arrays.fill(password, '\0');
                    passwordField.setText("");
                }
            }
        };

        loading.show();
        worker.execute();
    }

    private void register() {

        String username =
                InputValidator.sanitize(
                        usernameField.getText());

        char[] password =
                passwordField.getPassword();

        if (!InputValidator.isValidName(username)) {

            ErrorDialog.showError(
                    this,
                    "Enter a valid employee username.");

            Arrays.fill(password, '\0');

            return;
        }

        if (password.length < 8
                || password.length > 128) {

            ErrorDialog.showError(
                    this,
                    "Password must contain 8 to 128 characters.");

            Arrays.fill(password, '\0');

            return;
        }

        setButtonsEnabled(false);

        LoadingHelper loading =
                new LoadingHelper(
                        this,
                        "Registering employee...");

        SwingWorker<Boolean, Void> worker =
                new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground()
                    throws Exception {

                return authService.registerEmployee(
                        username,
                        password);
            }

            @Override
            protected void done() {

                loading.hide();

                setButtonsEnabled(true);

                try {

                    if (get()) {

                        ErrorDialog.showMessage(
                                LoginFrame.this,
                                "Registration successful. Please login.");

                        usernameField.requestFocusInWindow();

                    } else {

                        ErrorDialog.showError(
                                LoginFrame.this,
                                "Registration failed.");
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    ErrorDialog.showError(
                            LoginFrame.this,
                            "Registration interrupted.");

                } catch (ExecutionException e) {

                    Throwable cause = e.getCause();

                    ErrorDialog.showError(
                            LoginFrame.this,
                            cause instanceof IllegalArgumentException
                                    ? cause.getMessage()
                                    : "Registration failed.");

                } finally {

                    Arrays.fill(password, '\0');
                    passwordField.setText("");
                }
            }
        };

        loading.show();
        worker.execute();
    }

    private void setButtonsEnabled(boolean enabled) {

        loginButton.setEnabled(enabled);
        registerButton.setEnabled(enabled);
    }
}