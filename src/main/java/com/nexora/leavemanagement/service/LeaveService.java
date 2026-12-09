package com.nexora.leavemanagement.service;

import com.nexora.leavemanagement.model.*;
import com.nexora.leavemanagement.repository.LeaveRepository;
import com.nexora.leavemanagement.util.AnalyticsLogger;
import com.nexora.leavemanagement.util.InputValidator;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class LeaveService {

    private final LeaveRepository repository =
            new LeaveRepository();

    public boolean applyLeave(LeaveRequest leave)
            throws SQLException {

        validateLeave(leave);

        boolean saved = repository.saveLeave(leave);

        if (saved) {
            AnalyticsLogger.logLeaveApplied();
        }

        return saved;
    }

    private void validateLeave(LeaveRequest leave) {

        if (leave == null) {
            throw new IllegalArgumentException(
                    "Leave request is required.");
        }

        String name = InputValidator.sanitize(
                leave.getEmployeeName());

        String reason = InputValidator.sanitize(
                leave.getReason());

        if (!InputValidator.isValidName(name)) {
            throw new IllegalArgumentException(
                    "Enter a valid employee name.");
        }

        if (leave.getLeaveType() == null) {
            throw new IllegalArgumentException(
                    "Please select leave type.");
        }

        if (leave.getStartDate() == null
                || leave.getEndDate() == null) {

            throw new IllegalArgumentException(
                    "Please enter valid leave dates.");
        }

        if (leave.getStartDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Past dates are not allowed.");
        }

        if (leave.getEndDate().isBefore(
                leave.getStartDate())) {

            throw new IllegalArgumentException(
                    "End date cannot be before start date.");
        }

        if (!InputValidator.isValidReason(reason)) {
            throw new IllegalArgumentException(
                    "Reason is required and must not exceed 500 characters.");
        }

        leave.setEmployeeName(name);
        leave.setReason(reason);
    }

    public List<LeaveRequest> getAllLeaves()
            throws SQLException {

        return repository.getAllLeaves();
    }

    public List<LeaveRequest> getEmployeeLeaves(
            String name) throws SQLException {

        String cleanName = InputValidator.sanitize(name);

        if (!InputValidator.isValidName(cleanName)) {
            throw new IllegalArgumentException(
                    "Enter a valid employee name.");
        }

        return repository.getEmployeeLeaves(cleanName);
    }

    public boolean approveLeave(long id)
            throws SQLException {

        boolean updated = repository.updateLeaveStatus(
                id, LeaveStatus.APPROVED);

        if (updated) {
            AnalyticsLogger.logLeaveApproved(id);
        }

        return updated;
    }

    public boolean rejectLeave(long id)
            throws SQLException {

        boolean updated = repository.updateLeaveStatus(
                id, LeaveStatus.REJECTED);

        if (updated) {
            AnalyticsLogger.logLeaveRejected(id);
        }

        return updated;
    }
}