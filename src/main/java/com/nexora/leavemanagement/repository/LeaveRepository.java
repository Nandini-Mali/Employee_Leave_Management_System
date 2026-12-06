package com.nexora.leavemanagement.repository;

import com.nexora.leavemanagement.database.DatabaseConnection;
import com.nexora.leavemanagement.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LeaveRepository {

    public boolean saveLeave(LeaveRequest leave)
            throws SQLException {

        String overlapSql = """
                SELECT COUNT(*) FROM leave_requests
                WHERE LOWER(employee_name) = LOWER(?)
                AND status <> 'REJECTED'
                AND start_date <= ?
                AND end_date >= ?
                """;

        String insertSql = """
                INSERT INTO leave_requests
                (employee_name, leave_type, start_date,
                 end_date, reason, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection con =
                     DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                con.setTransactionIsolation(
                        Connection.TRANSACTION_SERIALIZABLE);

                try (PreparedStatement ps =
                             con.prepareStatement(overlapSql)) {

                    ps.setString(1, leave.getEmployeeName());
                    ps.setDate(2,
                            Date.valueOf(leave.getEndDate()));
                    ps.setDate(3,
                            Date.valueOf(leave.getStartDate()));

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next() && rs.getInt(1) > 0) {
                            throw new IllegalArgumentException(
                                    "You already have an overlapping leave request.");
                        }
                    }
                }

                try (PreparedStatement ps =
                             con.prepareStatement(insertSql)) {

                    ps.setString(1, leave.getEmployeeName());
                    ps.setString(2,
                            leave.getLeaveType().name());
                    ps.setDate(3,
                            Date.valueOf(leave.getStartDate()));
                    ps.setDate(4,
                            Date.valueOf(leave.getEndDate()));
                    ps.setString(5, leave.getReason());
                    ps.setString(6,
                            LeaveStatus.PENDING.name());

                    boolean saved =
                            ps.executeUpdate() == 1;

                    con.commit();

                    return saved;
                }

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public List<LeaveRequest> getAllLeaves()
            throws SQLException {

        List<LeaveRequest> leaves =
                new ArrayList<>();

        String sql = """
                SELECT * FROM leave_requests
                ORDER BY id DESC
                """;

        try (Connection con =
                     DatabaseConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                leaves.add(mapLeave(rs));
            }
        }

        return leaves;
    }

    public List<LeaveRequest> getEmployeeLeaves(
            String name) throws SQLException {

        List<LeaveRequest> leaves =
                new ArrayList<>();

        String sql = """
                SELECT * FROM leave_requests
                WHERE LOWER(employee_name) = LOWER(?)
                ORDER BY id DESC
                """;

        try (Connection con =
                     DatabaseConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setString(1, name);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    leaves.add(mapLeave(rs));
                }
            }
        }

        return leaves;
    }

    public boolean updateLeaveStatus(
            long id, LeaveStatus status)
            throws SQLException {

        String sql = """
                UPDATE leave_requests
                SET status = ?
                WHERE id = ?
                AND status = 'PENDING'
                """;

        try (Connection con =
                     DatabaseConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setLong(2, id);

            return ps.executeUpdate() == 1;
        }
    }

    private LeaveRequest mapLeave(ResultSet rs)
            throws SQLException {

        LeaveRequest leave = new LeaveRequest();

        leave.setId(rs.getLong("id"));

        leave.setEmployeeName(
                rs.getString("employee_name"));

        leave.setLeaveType(
                LeaveType.valueOf(
                        rs.getString("leave_type")));

        leave.setStartDate(
                rs.getDate("start_date").toLocalDate());

        leave.setEndDate(
                rs.getDate("end_date").toLocalDate());

        leave.setReason(
                rs.getString("reason"));

        leave.setStatus(
                LeaveStatus.valueOf(
                        rs.getString("status")));

        return leave;
    }
}
