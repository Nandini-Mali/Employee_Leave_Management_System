package com.nexora.leavemanagement.ui;

import com.nexora.leavemanagement.model.LeaveRequest;
import com.nexora.leavemanagement.service.LeaveService;
import com.nexora.leavemanagement.util.ErrorDialog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class MyLeavesPanel extends JPanel {

    private final LeaveService service =
            new LeaveService();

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

    private final JTable table =
            new JTable(model);

    private final JButton refreshButton =
            new JButton("Refresh");

    private final String employeeName;

    public MyLeavesPanel(String employeeName) {

        this.employeeName = employeeName;

        setLayout(new BorderLayout());

        JPanel top = new JPanel();
        top.add(refreshButton);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        refreshButton.addActionListener(
                e -> loadLeaves());

        loadLeaves();
    }

    private void loadLeaves() {

        refreshButton.setEnabled(false);
        model.setRowCount(0);

        new SwingWorker<List<LeaveRequest>, Void>() {

            @Override
            protected List<LeaveRequest> doInBackground()
                    throws Exception {

                return service.getEmployeeLeaves(
                        employeeName);
            }

            @Override
            protected void done() {

                refreshButton.setEnabled(true);

                try {
                    List<LeaveRequest> leaves = get();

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

                    if (leaves.isEmpty()) {
                        ErrorDialog.showMessage(
                                MyLeavesPanel.this,
                                "No leave requests found.");
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                } catch (ExecutionException e) {

                    ErrorDialog.showError(
                            MyLeavesPanel.this,
                            "Unable to load leave requests.");
                }
            }

        }.execute();
    }
}
