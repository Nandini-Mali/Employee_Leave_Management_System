package com.nexora.leavemanagement.ui;

import com.nexora.leavemanagement.model.User;
import com.nexora.leavemanagement.service.AuthService;
import com.nexora.leavemanagement.util.ErrorDialog;
import com.nexora.leavemanagement.util.LoadingHelper;
import com.nexora.leavemanagement.util.InputValidator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);

    private final JButton loginButton = new JButton("Login");
    private final JButton registerButton = new JButton("Register");

    private final AuthService authService = new AuthService();

    private final Color NAVY = new Color(23, 37, 84);
    private final Color BLUE = new Color(37, 99, 235);

    public LoginFrame() {

        setTitle("Employee Leave Management System");
        setSize(520, 390);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(480, 360));

        JPanel mainPanel = new JPanel(new BorderLayout(15, 25));
        mainPanel.setBackground(new Color(245, 247, 251));
        mainPanel.setBorder(
                new EmptyBorder(35, 35, 30, 35));

        // TITLE
        JLabel title = new JLabel(
                "EMPLOYEE LEAVE MANAGEMENT SYSTEM",
                SwingConstants.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 19));
        title.setForeground(NAVY);

        // FORM PANEL
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(245, 247, 251));

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(12, 8, 12, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.NONE;

        JLabel usernameLabel = new JLabel("Username:");
        JLabel passwordLabel = new JLabel("Password:");

        usernameLabel.setFont(
                new Font("Arial", Font.BOLD, 15));

        passwordLabel.setFont(
                new Font("Arial", Font.BOLD, 15));

        usernameLabel.setForeground(NAVY);
        passwordLabel.setForeground(NAVY);

        usernameLabel.setLabelFor(usernameField);
        passwordLabel.setLabelFor(passwordField);

        usernameField.setToolTipText("Enter your username");
        passwordField.setToolTipText("Enter your password");

        // TEXT FIELD DESIGN
        Dimension fieldSize = new Dimension(180, 30);

        usernameField.setPreferredSize(fieldSize);
        passwordField.setPreferredSize(fieldSize);

        usernameField.setBackground(Color.WHITE);
        passwordField.setBackground(Color.WHITE);

        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));

        // USERNAME
        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(usernameLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        form.add(usernameField, gbc);

        // PASSWORD
        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(passwordLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        form.add(passwordField, gbc);

        // BUTTONS - ORIGINAL FUNCTIONALITY
        loginButton.setMnemonic('L');
        registerButton.setMnemonic('R');

        loginButton.setPreferredSize(new Dimension(110, 35));
        registerButton.setPreferredSize(new Dimension(110, 35));

        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        registerButton.setFont(new Font("Arial", Font.BOLD, 14));
       
        JPanel buttons = new JPanel(new FlowLayout());
        buttons.setBackground(new Color(245, 247, 251));

        buttons.add(loginButton);
        buttons.add(registerButton);

        // MAIN PANEL
        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(form, BorderLayout.CENTER);
        mainPanel.add(buttons, BorderLayout.SOUTH);

        add(mainPanel);

        // EVENTS
        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> register());

        getRootPane().setDefaultButton(loginButton);
    }

    private void login() {

        String username =
                InputValidator.sanitize(usernameField.getText());

        char[] password = passwordField.getPassword();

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
                new LoadingHelper(this, "Logging in...");

        new SwingWorker<User, Void>() {

            @Override
            protected User doInBackground() throws Exception {
                return authService.login(username, password);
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

        }.execute();

        loading.show();
    }

    private void register() {

        String username =
                InputValidator.sanitize(usernameField.getText());

        char[] password = passwordField.getPassword();

        if (!InputValidator.isValidName(username)) {

            ErrorDialog.showError(
                    this,
                    "Enter a valid username.");

            Arrays.fill(password, '\0');
            return;
        }

        if (password.length < 8 || password.length > 128) {

            ErrorDialog.showError(
                    this,
                    "Password must contain 8 to 128 characters.");

            Arrays.fill(password, '\0');
            return;
        }

        setButtonsEnabled(false);

        LoadingHelper loading =
                new LoadingHelper(this, "Registering employee...");

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground() throws Exception {
                return authService.registerEmployee(username, password);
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

                        passwordField.setText("");
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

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

        }.execute();

        loading.show();
    }

    private void setButtonsEnabled(boolean enabled) {

        loginButton.setEnabled(enabled);
        registerButton.setEnabled(enabled);
    }
}
