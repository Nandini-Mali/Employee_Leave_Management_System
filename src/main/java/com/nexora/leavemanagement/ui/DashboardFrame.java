
package com.nexora.leavemanagement.ui;

import com.nexora.leavemanagement.model.User;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import java.awt.*;

public class DashboardFrame extends JFrame {

    private final Color NAVY = new Color(0, 31, 84);
    private final Color WHITE = Color.WHITE;
    private final Color LIGHT_BG = new Color(245, 248, 252);

    public DashboardFrame(User user) {

        setTitle("Employee Leave Management Dashboard");
        setSize(1050, 700);

        setMinimumSize(new Dimension(800, 550));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(LIGHT_BG);

        // Header Panel
        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(NAVY);

        header.setBorder(
                BorderFactory.createEmptyBorder(18, 25, 18, 25));

        // Welcome Label
        JLabel welcomeLabel = new JLabel(
                "Welcome, " + user.getUsername()
                        + "   |   Role: " + user.getRole());

        welcomeLabel.setFont(
                new Font("Arial", Font.BOLD, 18));

        welcomeLabel.setForeground(WHITE);

        // Logout Button
        JButton logoutButton = new JButton("Logout");

        logoutButton.setMnemonic('L');

        logoutButton.setPreferredSize(
                new Dimension(110, 38));

        logoutButton.setFont(
                new Font("Arial", Font.BOLD, 14));

        logoutButton.setBackground(WHITE);
        logoutButton.setForeground(NAVY);

        logoutButton.setFocusPainted(false);
        logoutButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        header.add(welcomeLabel, BorderLayout.WEST);
        header.add(logoutButton, BorderLayout.EAST);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();

        tabs.getAccessibleContext().setAccessibleName(
                "Leave management dashboard");

        tabs.setFont(
                new Font("Arial", Font.BOLD, 15));

        tabs.setBackground(WHITE);
        tabs.setForeground(NAVY);

        // Manager Dashboard
        if ("MANAGER".equalsIgnoreCase(user.getRole())) {

            tabs.addTab(
                    "Manage Leave Requests",
                    new ManagerPanel());

        }

        // Employee Dashboard
        else if ("EMPLOYEE".equalsIgnoreCase(user.getRole())) {

            tabs.addTab(
                    "Apply Leave",
                    new ApplyLeavePanel(user.getUsername()));

            tabs.addTab(
                    "My Leaves",
                    new MyLeavesPanel(user.getUsername()));

        }

        else {

            throw new IllegalArgumentException(
                    "Invalid user role.");
        }

        // Logout Action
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

        // Add Components
        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(tabs, BorderLayout.CENTER);

        add(mainPanel);
    }
}
