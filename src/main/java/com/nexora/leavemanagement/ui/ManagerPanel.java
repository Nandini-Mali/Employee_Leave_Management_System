
package com.nexora.leavemanagement.ui;

import com.nexora.leavemanagement.model.LeaveRequest;
import com.nexora.leavemanagement.model.LeaveStatus;
import com.nexora.leavemanagement.service.LeaveService;
import com.nexora.leavemanagement.util.ErrorDialog;
import com.nexora.leavemanagement.util.LoadingHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class ManagerPanel extends JPanel {

    private final LeaveService service = new LeaveService();

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new String[]{
                            "ID",
                            "Employee",
                            "Leave Type",
                            "Start Date",
                            "End Date",
                            "Reason",
                            "Status"
                    }, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable table = new JTable(model);

    private final JButton approveButton = new JButton("Approve");
    private final JButton rejectButton = new JButton("Reject");
    private final JButton refreshButton = new JButton("Refresh");

    private final JLabel emptyLabel =
            new JLabel("No leave requests found.",
                    SwingConstants.CENTER);

    public ManagerPanel() {

        setLayout(new BorderLayout(10, 10));

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.CENTER));

        // Dark foreground text (no background change)
        Color darkText = new Color(20, 35, 60);

        approveButton.setForeground(darkText);
        rejectButton.setForeground(darkText);
        refreshButton.setForeground(darkText);

        approveButton.setFont(
                new Font("Arial", Font.BOLD, 14));

        rejectButton.setFont(
                new Font("Arial", Font.BOLD, 14));

        refreshButton.setFont(
                new Font("Arial", Font.BOLD, 14));

        approveButton.setMnemonic('A');
        rejectButton.setMnemonic('J');
        refreshButton.setMnemonic('R');

        buttons.add(approveButton);
        buttons.add(rejectButton);
        buttons.add(refreshButton);

        table.setRowHeight(30);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);

        // Dark table headings
        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14));

        table.getTableHeader().setForeground(
                new Color(20, 35, 60));

        table.setFont(
                new Font("Arial", Font.PLAIN, 13));

        emptyLabel.setFont(
                new Font("Arial", Font.PLAIN, 16));

        emptyLabel.setForeground(
                new Color(20, 35, 60));

        add(buttons, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(emptyLabel, BorderLayout.SOUTH);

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
        emptyLabel.setText("Loading leave requests...");

        Window window = SwingUtilities.getWindowAncestor(this);

        LoadingHelper loading =
                new LoadingHelper(window, "Loading all leave requests...");

        new SwingWorker<List<LeaveRequest>, Void>() {

            @Override
            protected List<LeaveRequest> doInBackground()
                    throws Exception {

                return service.getAllLeaves();
            }

            @Override
            protected void done() {

                loading.hide();
                setButtonsEnabled(true);

                try {

                    List<LeaveRequest> leaves = get();

                    model.setRowCount(0);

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

                    emptyLabel.setVisible(leaves.isEmpty());

                    if (leaves.isEmpty()) {
                        emptyLabel.setText("No leave requests found.");
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                } catch (ExecutionException e) {

                    emptyLabel.setVisible(true);
                    emptyLabel.setText("Unable to load leave requests.");

                    ErrorDialog.showError(
                            ManagerPanel.this,
                            "Unable to load leave requests.");
                }
            }

        }.execute();

        loading.show();
    }

    private void updateStatus(boolean approve) {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            ErrorDialog.showError(
                    this,
                    "Please select a leave request.");

            return;
        }

        int row = table.convertRowIndexToModel(selectedRow);

        long id = ((Number) model.getValueAt(row, 0)).longValue();

        String status = model.getValueAt(row, 6).toString();

        if (!LeaveStatus.PENDING.name().equals(status)) {

            ErrorDialog.showError(
                    this,
                    "Only pending requests can be updated.");

            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                approve
                        ? "Are you sure you want to approve this request?"
                        : "Are you sure you want to reject this request?",
                "Confirm Action",
                JOptionPane.YES_NO_OPTION);

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        setButtonsEnabled(false);

        Window window = SwingUtilities.getWindowAncestor(this);

        LoadingHelper loading =
                new LoadingHelper(window, "Updating leave request...");

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground() throws Exception {

                return approve
                        ? service.approveLeave(id)
                        : service.rejectLeave(id);
            }

            @Override
            protected void done() {

                loading.hide();

                try {

                    if (get()) {

                        ErrorDialog.showMessage(
                                ManagerPanel.this,
                                approve
                                        ? "Leave approved successfully."
                                        : "Leave rejected successfully.");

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
                            "Unable to update leave request.");

                } finally {

                    loadLeaves();
                }
            }

        }.execute();

        loading.show();
    }

    private void setButtonsEnabled(boolean enabled) {

        approveButton.setEnabled(enabled);
        rejectButton.setEnabled(enabled);
        refreshButton.setEnabled(enabled);
    }
}
