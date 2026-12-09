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

    private final JButton approveButton =
            new JButton("Approve");

    private final JButton rejectButton =
            new JButton("Reject");

    private final JButton refreshButton =
            new JButton("Refresh");

    private final JLabel emptyLabel =
            new JLabel(
                    "<html><center>No data found.<br>"
                            + "There are no leave requests available."
                            + "</center></html>",
                    SwingConstants.CENTER);

    private final JPanel tableContainer =
            new JPanel(new CardLayout());

    public ManagerPanel() {

        setLayout(new BorderLayout(10, 10));

        setBackground(Color.WHITE);

        setBorder(
                BorderFactory.createEmptyBorder(
                        20, 20, 20, 20));

        createUI();

        approveButton.addActionListener(
                e -> updateStatus(true));

        rejectButton.addActionListener(
                e -> updateStatus(false));

        refreshButton.addActionListener(
                e -> loadLeaves());

        loadLeaves();
    }

    private void createUI() {

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 10));

        buttons.setBackground(Color.WHITE);

        styleButton(approveButton, 'A');
        styleButton(rejectButton, 'J');
        styleButton(refreshButton, 'R');

        approveButton.setToolTipText(
                "Approve selected pending leave request");

        rejectButton.setToolTipText(
                "Reject selected pending leave request");

        refreshButton.setToolTipText(
                "Refresh all employee leave requests");

        buttons.add(approveButton);
        buttons.add(rejectButton);
        buttons.add(refreshButton);

        table.setRowHeight(34);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);

        table.setSelectionBackground(Color.LIGHT_GRAY);
        table.setSelectionForeground(Color.BLACK);

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14));

        table.getTableHeader().setReorderingAllowed(false);

        table.getAccessibleContext()
                .setAccessibleName(
                        "All employee leave requests");

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(180, 180, 180)));

        emptyLabel.setFont(
                new Font("Arial", Font.BOLD, 17));

        emptyLabel.setForeground(Color.DARK_GRAY);
        emptyLabel.setBackground(Color.WHITE);
        emptyLabel.setOpaque(true);

        tableContainer.add(scrollPane, "TABLE");
        tableContainer.add(emptyLabel, "EMPTY");

        add(buttons, BorderLayout.NORTH);
        add(tableContainer, BorderLayout.CENTER);
    }

    private void styleButton(JButton button, char mnemonic) {

        button.setFont(
                new Font("Arial", Font.BOLD, 13));

        button.setBackground(Color.BLACK);
        button.setForeground(Color.DARK_GRAY);

        button.setMnemonic(mnemonic);

        button.setPreferredSize(
                new Dimension(125, 38));
    }

    private void loadLeaves() {

        setButtonsEnabled(false);

        Window window =
                SwingUtilities.getWindowAncestor(this);

        LoadingHelper loading =
                new LoadingHelper(
                        window,
                        "Loading all leave requests...");

        SwingWorker<List<LeaveRequest>, Void> worker =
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

                    CardLayout layout =
                            (CardLayout) tableContainer.getLayout();

                    if (leaves.isEmpty()) {
                        layout.show(tableContainer, "EMPTY");
                    } else {
                        layout.show(tableContainer, "TABLE");
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    ErrorDialog.showError(
                            ManagerPanel.this,
                            "Loading operation interrupted.");

                } catch (ExecutionException e) {

                    ErrorDialog.showRetryDialog(
                            ManagerPanel.this,
                            "Unable to load leave requests.",
                            () -> loadLeaves());
                }
            }
        };

        loading.show();
        worker.execute();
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

        long id = ((Number) model.getValueAt(row, 0))
                .longValue();

        String status =
                String.valueOf(model.getValueAt(row, 6));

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

        updateStatusById(id, approve);
    }

    private void updateStatusById(
            long id, boolean approve) {

        setButtonsEnabled(false);

        Window window =
                SwingUtilities.getWindowAncestor(this);

        LoadingHelper loading =
                new LoadingHelper(
                        window,
                        "Updating leave request...");

        SwingWorker<Boolean, Void> worker =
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

                loading.hide();
                setButtonsEnabled(true);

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
                                "This request has already been processed.");
                    }

                    loadLeaves();

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    ErrorDialog.showError(
                            ManagerPanel.this,
                            "Operation interrupted.");

                } catch (ExecutionException e) {

                    ErrorDialog.showRetryDialog(
                            ManagerPanel.this,
                            "Unable to update leave request.",
                            () -> updateStatusById(id, approve));
                }
            }
        };

        loading.show();
        worker.execute();
    }

    private void setButtonsEnabled(boolean enabled) {

        approveButton.setEnabled(enabled);
        rejectButton.setEnabled(enabled);
        refreshButton.setEnabled(enabled);
    }
}