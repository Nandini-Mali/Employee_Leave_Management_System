package com.nexora.leavemanagement.service;

import com.nexora.leavemanagement.model.*;
import com.nexora.leavemanagement.repository.LeaveRepository;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class LeaveService {

    private final LeaveRepository repository;

    public LeaveService() {
        repository = new LeaveRepository();
    }

    public boolean applyLeave(LeaveRequest leave)
            throws SQLException {

        validateLeave(leave);

        boolean overlap = repository.hasOverlappingLeave(
                leave.getEmployeeName(),
                Date.valueOf(leave.getStartDate()),
                Date.valueOf(leave.getEndDate()));

        if (overlap) {
            throw new IllegalArgumentException(
                    "You already have an overlapping leave request.");
        }

        boolean saved = repository.saveLeave(leave);

        if (saved) {
            System.out.println("Analytics: Leave application completed.");
        }

        return saved;
    }

    private void validateLeave(LeaveRequest leave) {

        if (leave == null) {
            throw new IllegalArgumentException("Leave request is required.");
        }

        if (leave.getEmployeeName() == null
                || leave.getEmployeeName().isBlank()) {
            throw new IllegalArgumentException("Employee name is required.");
        }

        if (leave.getLeaveType() == null) {
            throw new IllegalArgumentException("Select leave type.");
        }

        if (leave.getStartDate() == null
                || leave.getEndDate() == null) {
            throw new IllegalArgumentException("Enter valid leave dates.");
        }

        if (leave.getEndDate().isBefore(leave.getStartDate())) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date.");
        }

        if (leave.getStartDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Past dates are not allowed.");
        }

        if (leave.getReason() == null
                || leave.getReason().isBlank()) {
            throw new IllegalArgumentException("Leave reason is required.");
        }

        if (leave.getEmployeeName().length() > 100
                || leave.getReason().length() > 500) {
            throw new IllegalArgumentException("Input length exceeded.");
        }
    }

    public List<LeaveRequest> getAllLeaves() throws SQLException {
        return repository.getAllLeaves();
    }

    public List<LeaveRequest> getEmployeeLeaves(String name)
            throws SQLException {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Employee name is required.");
        }

        return repository.getEmployeeLeaves(name.trim());
    }

    public boolean approveLeave(long id) throws SQLException {

        boolean updated = repository.updateLeaveStatus(
                id, LeaveStatus.APPROVED);

        if (updated) {
            System.out.println("Analytics: Leave approved.");
        }

        return updated;
    }

    public boolean rejectLeave(long id) throws SQLException {

        boolean updated = repository.updateLeaveStatus(
                id, LeaveStatus.REJECTED);

        if (updated) {
            System.out.println("Analytics: Leave rejected.");
        }

        return updated;
    }
}