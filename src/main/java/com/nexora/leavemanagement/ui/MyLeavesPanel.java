
package com.nexora.leavemanagement.ui;

import com.nexora.leavemanagement.model.LeaveRequest;
import com.nexora.leavemanagement.service.LeaveService;
import com.nexora.leavemanagement.util.ErrorDialog;
import com.nexora.leavemanagement.util.LoadingHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class MyLeavesPanel extends JPanel {

    private final LeaveService service = new LeaveService();

    private final Color NAVY = new Color(0, 31, 84);
    private final Color DARK_TEXT = new Color(20, 35, 60);
    private final Color LIGHT_BG = new Color(245, 248, 252);
    private final Color WHITE = Color.WHITE;
    private final Color BORDER = new Color(205, 215, 230);

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new String[]{
                            "ID",
                            "Leave Type",
                            "Start Date",
                            "End Date",
                            "Reason",
                            "Status"
                    }, 0) {

                @Override
                public boolean isCellEditable(
                        int row, int column) {

                    return false;
                }
            };

    private final JTable table = new JTable(model);

    private final JButton refreshButton =
            new JButton("Refresh");

    private final JLabel emptyLabel =
            new JLabel(
                    "No leave requests found.",
                    SwingConstants.CENTER);

    private final String employeeName;

    public MyLeavesPanel(String employeeName) {

        this.employeeName = employeeName;

        setLayout(new BorderLayout(15, 15));
        setBackground(LIGHT_BG);

        setBorder(
                BorderFactory.createEmptyBorder(
                        20, 25, 20, 25));

        // Top Panel
        JPanel top = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        top.setBackground(LIGHT_BG);

        // Refresh Button Styling
        refreshButton.setMnemonic('R');

        refreshButton.setFont(
                new Font("Arial", Font.BOLD, 14));

        refreshButton.setPreferredSize(
                new Dimension(110, 35));

        refreshButton.setBackground(NAVY);
        refreshButton.setForeground(WHITE);

        refreshButton.setOpaque(true);
        refreshButton.setContentAreaFilled(true);
        refreshButton.setBorderPainted(false);
        refreshButton.setFocusPainted(false);

        refreshButton.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        top.add(refreshButton);

        // Table Design
        table.setRowHeight(32);

        table.setFont(
                new Font("Arial", Font.PLAIN, 13));

        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        table.setBackground(WHITE);
        table.setForeground(DARK_TEXT);

        table.setGridColor(
                new Color(225, 230, 238));

        table.setShowGrid(true);

        table.setSelectionBackground(
                new Color(220, 232, 248));

        table.setSelectionForeground(DARK_TEXT);

        table.setIntercellSpacing(
                new Dimension(8, 4));

        // Table Header
        JTableHeader header = table.getTableHeader();

        header.setPreferredSize(
                new Dimension(0, 40));

        header.setFont(
                new Font("Arial", Font.BOLD, 14));

        header.setForeground(DARK_TEXT);
        header.setBackground(WHITE);
        header.setReorderingAllowed(false);

        // Scroll Pane
        JScrollPane scrollPane =
                new JScrollPane(table);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(BORDER));

        scrollPane.getViewport().setBackground(WHITE);

        // Empty Message
        emptyLabel.setFont(
                new Font("Arial", Font.PLAIN, 16));

        emptyLabel.setForeground(DARK_TEXT);

        emptyLabel.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 10, 10, 10));

        // Add Components
        add(top, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(emptyLabel, BorderLayout.SOUTH);

        // Refresh Event
        refreshButton.addActionListener(
                e -> loadLeaves());

        // Initial Loading
        loadLeaves();
    }

    private void loadLeaves() {

        refreshButton.setEnabled(false);

        emptyLabel.setText(
                "Loading leave requests...");

        Window window =
                SwingUtilities.getWindowAncestor(this);

        LoadingHelper loading =
                new LoadingHelper(
                        window,
                        "Loading your leave requests...");

        new SwingWorker<List<LeaveRequest>, Void>() {

            @Override
            protected List<LeaveRequest> doInBackground()
                    throws Exception {

                return service.getEmployeeLeaves(employeeName);
            }

            @Override
            protected void done() {

                loading.hide();

                refreshButton.setEnabled(true);

                try {

                    List<LeaveRequest> leaves = get();

                    model.setRowCount(0);

                    for (LeaveRequest leave : leaves) {

                        model.addRow(new Object[]{
                                leave.getId(),
                                leave.getLeaveType(),
                                leave.getStartDate(),
                                leave.getEndDate(),
                                leave.getReason(),
                                leave.getStatus()
                        });
                    }

                    emptyLabel.setVisible(leaves.isEmpty());

                    if (leaves.isEmpty()) {

                        emptyLabel.setText(
                                "No leave requests found.");
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                } catch (ExecutionException e) {

                    emptyLabel.setVisible(true);

                    emptyLabel.setText(
                            "Unable to load leave requests.");

                    ErrorDialog.showError(
                            MyLeavesPanel.this,
                            "Unable to load leave requests. Please retry.");
                }
            }

        }.execute();

        loading.show();
    }
}
