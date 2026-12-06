package com.nexora.leavemanagement.ui;

import com.nexora.leavemanagement.model.LeaveRequest;
import com.nexora.leavemanagement.model.LeaveStatus;
import com.nexora.leavemanagement.service.LeaveService;
import com.nexora.leavemanagement.util.ErrorDialog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class ManagerPanel extends JPanel {

    private final LeaveService service =
            new LeaveService();

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new String[]{
                            "ID",
                            "Employee",
                            "Type",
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

    private final JButton approveButton =
            new JButton("Approve");

    private final JButton rejectButton =
            new JButton("Reject");

    private final JButton refreshButton =
            new JButton("Refresh");

    public ManagerPanel() {

        setLayout(new BorderLayout());

        JPanel buttons = new JPanel();

        buttons.add(approveButton);
        buttons.add(rejectButton);
        buttons.add(refreshButton);

        add(buttons, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        approveButton.addActionListener(
                e -> updateStatus(true));

        rejectButton.addActionListener(
                e -> updateStatus(false));

        refreshButton.addActionListener(
                e -> loadLeaves());

        loadLeaves();
    }

    private void loadLeaves() {

        setButtonsEnabled(false);
        model.setRowCount(0);

        new SwingWorker<List<LeaveRequest>, Void>() {

            @Override
            protected List<LeaveRequest> doInBackground()
                    throws Exception {

                return service.getAllLeaves();
            }

            @Override
            protected void done() {

                setButtonsEnabled(true);

                try {
                    List<LeaveRequest> leaves = get();

                    for (LeaveRequest leave : leaves) {

                        model.addRow(new Object[]{
                                leave.getId(),
                                leave.getEmployeeName(),
                                leave.getLeaveType(),
                                leave.getStartDate(),
                                leave.getEndDate(),
                                leave.getReason(),
                                leave.getStatus()
                        });
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                } catch (ExecutionException e) {

                    ErrorDialog.showError(
                            ManagerPanel.this,
                            "Unable to load leave requests.");
                }
            }

        }.execute();
    }

    private void updateStatus(boolean approve) {

        int row = table.getSelectedRow();

        if (row == -1) {
            ErrorDialog.showError(
                    this,
                    "Please select a leave request.");
            return;
        }

        int modelRow =
                table.convertRowIndexToModel(row);

        long id = ((Number) model.getValueAt(
                modelRow, 0)).longValue();

        String status =
                model.getValueAt(modelRow, 6).toString();

        if (!LeaveStatus.PENDING.name().equals(status)) {

            ErrorDialog.showError(
                    this,
                    "Only pending requests can be updated.");

            return;
        }

        setButtonsEnabled(false);

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground()
                    throws Exception {

                return approve
                        ? service.approveLeave(id)
                        : service.rejectLeave(id);
            }

            @Override
            protected void done() {

                try {
                    if (get()) {

                        ErrorDialog.showMessage(
                                ManagerPanel.this,
                                approve
                                        ? "Leave approved successfully!"
                                        : "Leave rejected successfully!");

                    } else {

                        ErrorDialog.showError(
                                ManagerPanel.this,
                                "Request already processed.");
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                } catch (ExecutionException e) {

                    ErrorDialog.showError(
                            ManagerPanel.this,
                            "Unable to update request.");

                } finally {
                    loadLeaves();
                }
            }

        }.execute();
    }

    private void setButtonsEnabled(boolean enabled) {

        approveButton.setEnabled(enabled);
        rejectButton.setEnabled(enabled);
        refreshButton.setEnabled(enabled);
    }
}
