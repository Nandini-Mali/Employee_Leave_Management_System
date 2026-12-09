package com.nexora.leavemanagement.ui;

import com.nexora.leavemanagement.model.LeaveRequest;
import com.nexora.leavemanagement.service.LeaveService;
import com.nexora.leavemanagement.util.ErrorDialog;
import com.nexora.leavemanagement.util.LoadingHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class MyLeavesPanel extends JPanel {

    private final LeaveService service = new LeaveService();

    private final String employeeName;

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
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);

    private final JButton refreshButton =
            new JButton("Refresh");

    private final JLabel emptyLabel =
            new JLabel(
                    "<html><center>No data found.<br>"
                            + "You have not submitted any leave requests yet."
                            + "</center></html>",
                    SwingConstants.CENTER);

    private final JPanel tableContainer =
            new JPanel(new CardLayout());

    public MyLeavesPanel(String employeeName) {

        this.employeeName = employeeName;

        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        setBorder(
                BorderFactory.createEmptyBorder(
                        20, 20, 20, 20));

        createUI();

        refreshButton.addActionListener(e -> loadLeaves());

        loadLeaves();
    }

    private void createUI() {

        JPanel top = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        top.setBackground(Color.WHITE);

        refreshButton.setMnemonic('R');
        refreshButton.setBackground(Color.BLACK);
        refreshButton.setForeground(Color.DARK_GRAY);
        refreshButton.setToolTipText(
                "Refresh your leave requests");

        top.add(refreshButton);

        table.setRowHeight(35);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        table.setBackground(Color.WHITE);
        table.setForeground(Color.BLACK);
        table.setSelectionBackground(Color.LIGHT_GRAY);
        table.setSelectionForeground(Color.BLACK);

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14));

        table.getTableHeader().setReorderingAllowed(false);

        table.getAccessibleContext()
                .setAccessibleName("My leave requests table");

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(180, 180, 180)));

        emptyLabel.setFont(
                new Font("Arial", Font.BOLD, 17));

        emptyLabel.setForeground(Color.DARK_GRAY);
        emptyLabel.setBackground(Color.WHITE);
        emptyLabel.setOpaque(true);

        emptyLabel.getAccessibleContext()
                .setAccessibleName("No leave requests found");

        tableContainer.setBackground(Color.WHITE);

        tableContainer.add(scrollPane, "TABLE");
        tableContainer.add(emptyLabel, "EMPTY");

        add(top, BorderLayout.NORTH);
        add(tableContainer, BorderLayout.CENTER);
    }

    private void loadLeaves() {

        refreshButton.setEnabled(false);

        Window window =
                SwingUtilities.getWindowAncestor(this);

        LoadingHelper loading =
                new LoadingHelper(
                        window,
                        "Loading your leave requests...");

        SwingWorker<List<LeaveRequest>, Void> worker =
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
                            MyLeavesPanel.this,
                            "Loading operation interrupted.");

                } catch (ExecutionException e) {

                    ErrorDialog.showRetryDialog(
                            MyLeavesPanel.this,
                            "Unable to load leave requests.",
                            () -> loadLeaves());
                }
            }
        };

        loading.show();
        worker.execute();
    }
}