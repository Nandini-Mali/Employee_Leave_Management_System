package com.nexora.leavemanagement.ui;

import com.nexora.leavemanagement.model.User;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {

    private final Color BLACK = Color.BLACK;
    private final Color WHITE = Color.WHITE;
    private final Color LIGHT_GREY = new Color(240, 240, 240);

    public DashboardFrame(User user) {

        setTitle("Employee Leave Management System");

        setSize(1100, 720);

        setMinimumSize(new Dimension(800, 550));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        createDashboard(user);
    }

    private void createDashboard(User user) {

        JPanel mainPanel =
                new JPanel(new BorderLayout());

        mainPanel.setBackground(LIGHT_GREY);

        // Header

        JPanel header =
                new JPanel(new BorderLayout());

        header.setBackground(BLACK);

        header.setBorder(
                BorderFactory.createEmptyBorder(
                        18, 25, 18, 25));

        JLabel welcomeLabel = new JLabel(
                "Welcome, " + user.getUsername()
                        + "  |  Role: " + user.getRole());

        welcomeLabel.setFont(
                new Font("Arial", Font.BOLD, 18));

        welcomeLabel.setForeground(WHITE);

        JButton logoutButton =
                new JButton("Logout");

        logoutButton.setMnemonic('L');

        logoutButton.setBackground(WHITE);
        logoutButton.setForeground(BLACK);

        logoutButton.setFont(
                new Font("Arial", Font.BOLD, 14));

        logoutButton.setPreferredSize(
                new Dimension(110, 38));

        logoutButton.setToolTipText(
                "Logout from your account");

        logoutButton.getAccessibleContext()
                .setAccessibleName("Logout button");

        header.add(welcomeLabel, BorderLayout.WEST);

        header.add(logoutButton, BorderLayout.EAST);

        // Tabs

        JTabbedPane tabs = new JTabbedPane();

        tabs.setFont(
                new Font("Arial", Font.BOLD, 15));

        tabs.setBackground(WHITE);
        tabs.setForeground(BLACK);

        tabs.getAccessibleContext()
                .setAccessibleName(
                        "Leave management dashboard");

        if ("MANAGER".equalsIgnoreCase(user.getRole())) {

            tabs.addTab(
                    "Manage Leave Requests",
                    new ManagerPanel());

        } else if ("EMPLOYEE".equalsIgnoreCase(user.getRole())) {

            tabs.addTab(
                    "Apply Leave",
                    new ApplyLeavePanel(user.getUsername()));

            tabs.addTab(
                    "My Leaves",
                    new MyLeavesPanel(user.getUsername()));

        } else {

            throw new IllegalArgumentException(
                    "Invalid user role.");
        }

        // Logout action

        logoutButton.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to logout?",
                    "Logout",
                    JOptionPane.YES_NO_OPTION);

            if (choice == JOptionPane.YES_OPTION) {

                new LoginFrame().setVisible(true);

                dispose();
            }
        });

        mainPanel.add(header, BorderLayout.NORTH);

        mainPanel.add(tabs, BorderLayout.CENTER);

        add(mainPanel);
    }
}