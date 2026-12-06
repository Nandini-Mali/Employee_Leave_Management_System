package com.nexora.leavemanagement.ui;

import com.nexora.leavemanagement.model.User;
import com.nexora.leavemanagement.service.AuthService;
import com.nexora.leavemanagement.util.ErrorDialog;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.Arrays;

public class LoginFrame extends JFrame {

    private final JTextField usernameField =
            new JTextField(20);

    private final JPasswordField passwordField =
            new JPasswordField(20);

    private final AuthService authService =
            new AuthService();

    public LoginFrame() {

        setTitle("NEXORA - Employee Leave Management");
        setSize(430, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel =
                new JPanel(new GridLayout(5, 2, 10, 15));

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        30, 30, 30, 30));

        JLabel title = new JLabel(
                "NEXORA EMPLOYEE PORTAL",
                SwingConstants.CENTER);

        title.setFont(
                new Font("Arial", Font.BOLD, 18));

        panel.add(title);
        panel.add(new JLabel());

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        JButton loginButton =
                new JButton("Login");

        JButton registerButton =
                new JButton("Register");

        panel.add(loginButton);
        panel.add(registerButton);

        loginButton.addActionListener(
                e -> login());

        registerButton.addActionListener(
                e -> register());

        add(panel);
    }

    private void login() {

        char[] password =
                passwordField.getPassword();

        try {
            User user = authService.login(
                    usernameField.getText(),
                    password);

            DashboardFrame dashboard =
                    new DashboardFrame(user);

            dashboard.setVisible(true);
            dispose();

        } catch (IllegalArgumentException | SQLException e) {

            ErrorDialog.showError(
                    this,
                    e instanceof IllegalArgumentException
                            ? e.getMessage()
                            : "Login failed. Please retry.");

        } finally {
            Arrays.fill(password, '\0');
            passwordField.setText("");
        }
    }

    private void register() {

        char[] password =
                passwordField.getPassword();

        try {
            boolean registered =
                    authService.registerEmployee(
                            usernameField.getText(),
                            password);

            if (registered) {
                ErrorDialog.showMessage(
                        this,
                        "Employee registered successfully. Please login.");
            }

        } catch (IllegalArgumentException | SQLException e) {

            ErrorDialog.showError(
                    this,
                    e instanceof IllegalArgumentException
                            ? e.getMessage()
                            : "Registration failed. Please retry.");

        } finally {
            Arrays.fill(password, '\0');
            passwordField.setText("");
        }
    }
}
