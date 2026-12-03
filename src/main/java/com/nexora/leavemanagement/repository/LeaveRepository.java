package com.nexora.leavemanagement.repository;

import com.nexora.leavemanagement.database.DatabaseConnection;
import com.nexora.leavemanagement.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LeaveRepository {

    // Apply for leave
    public boolean saveLeave(LeaveRequest leave) throws SQLException {

        String sql = "INSERT INTO leave_requests "
                + "(employee_name, leave_type, start_date, end_date, reason, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, leave.getEmployeeName());
            ps.setString(2, leave.getLeaveType().name());
            ps.setDate(3, Date.valueOf(leave.getStartDate()));
            ps.setDate(4, Date.valueOf(leave.getEndDate()));
            ps.setString(5, leave.getReason());
            ps.setString(6, LeaveStatus.PENDING.name());

            return ps.executeUpdate() > 0;
        }
    }

    // Get all leave requests
    public List<LeaveRequest> getAllLeaves() throws SQLException {

        List<LeaveRequest> leaves = new ArrayList<>();

        String sql = "SELECT * FROM leave_requests ORDER BY id DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                leaves.add(mapLeave(rs));
            }
        }

        return leaves;
    }

    // Get employee leave requests
    public List<LeaveRequest> getEmployeeLeaves(String employeeName)
            throws SQLException {

        List<LeaveRequest> leaves = new ArrayList<>();

        String sql = "SELECT * FROM leave_requests "
                + "WHERE LOWER(employee_name) = LOWER(?) ORDER BY id DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, employeeName);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    leaves.add(mapLeave(rs));
                }
            }
        }

        return leaves;
    }

    // Check overlapping leave
    public boolean hasOverlappingLeave(
            String employeeName,
            Date startDate,
            Date endDate) throws SQLException {

        String sql = "SELECT COUNT(*) FROM leave_requests "
                + "WHERE LOWER(employee_name) = LOWER(?) "
                + "AND status <> 'REJECTED' "
                + "AND start_date <= ? AND end_date >= ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, employeeName);
            ps.setDate(2, endDate);
            ps.setDate(3, startDate);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // Approve or reject leave
    public boolean updateLeaveStatus(long id, LeaveStatus status)
            throws SQLException {

        String sql = "UPDATE leave_requests SET status = ? "
                + "WHERE id = ? AND status = 'PENDING'";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setLong(2, id);

            return ps.executeUpdate() > 0;
        }
    }

    // Convert database row into Java object
    private LeaveRequest mapLeave(ResultSet rs) throws SQLException {

        LeaveRequest leave = new LeaveRequest();

        leave.setId(rs.getLong("id"));
        leave.setEmployeeName(rs.getString("employee_name"));
        leave.setLeaveType(
                LeaveType.valueOf(rs.getString("leave_type")));
        leave.setStartDate(
                rs.getDate("start_date").toLocalDate());
        leave.setEndDate(
                rs.getDate("end_date").toLocalDate());
        leave.setReason(rs.getString("reason"));
        leave.setStatus(
                LeaveStatus.valueOf(rs.getString("status")));

        return leave;
    }
}