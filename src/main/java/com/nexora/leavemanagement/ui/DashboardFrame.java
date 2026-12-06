package com.nexora.leavemanagement.ui;

import com.nexora.leavemanagement.model.User;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {

    public DashboardFrame(User user) {

        setTitle("NEXORA - Dashboard");
        setSize(1000, 650);

        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        JPanel mainPanel =
                new JPanel(new BorderLayout());

        JPanel header =
                new JPanel(new BorderLayout());

        JLabel welcome = new JLabel(
                "Welcome, " + user.getUsername()
                        + " (" + user.getRole() + ")");

        welcome.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 20, 15, 20));

        JButton logoutButton =
                new JButton("Logout");

        header.add(welcome, BorderLayout.WEST);
        header.add(logoutButton, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();

        if ("MANAGER".equals(user.getRole())) {

            tabs.addTab(
                    "Manage Leave Requests",
                    new ManagerPanel());

        } else if ("EMPLOYEE".equals(user.getRole())) {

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

        logoutButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(tabs, BorderLayout.CENTER);

        add(mainPanel);
    }
}
