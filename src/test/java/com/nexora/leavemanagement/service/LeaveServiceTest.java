package com.nexora.leavemanagement.service;

import com.nexora.leavemanagement.model.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LeaveServiceTest {

    private final LeaveService service = new LeaveService();

    // 1. Valid Leave Request
    @Test
    void testValidLeaveRequest() throws Exception {

        LeaveRequest leave = new LeaveRequest(
                "ValidTester",
                LeaveType.CASUAL_LEAVE,
                LocalDate.now().plusDays(10),
                LocalDate.now().plusDays(11),
                "Personal work"
        );

        assertTrue(service.applyLeave(leave));
    }

    // 2. Invalid Employee Name
    @Test
    void testInvalidEmployeeName() {

        LeaveRequest leave = new LeaveRequest(
                "",
                LeaveType.CASUAL_LEAVE,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(2),
                "Personal work"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.applyLeave(leave)
        );
    }

    // 3. Invalid Date Range
    @Test
    void testInvalidDateRange() {

        LeaveRequest leave = new LeaveRequest(
                "Rahul",
                LeaveType.SICK_LEAVE,
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(2),
                "Medical reason"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.applyLeave(leave)
        );
    }

    // 4. Missing Reason
    @Test
    void testMissingReason() {

        LeaveRequest leave = new LeaveRequest(
                "Rahul",
                LeaveType.CASUAL_LEAVE,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(2),
                ""
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.applyLeave(leave)
        );
    }

    // 5. Overlapping Leave
    @Test
    void testOverlappingLeave() throws Exception {

        LocalDate start = LocalDate.now().plusDays(20);
        LocalDate end = LocalDate.now().plusDays(22);

        LeaveRequest firstLeave = new LeaveRequest(
                "OverlapTester",
                LeaveType.CASUAL_LEAVE,
                start,
                end,
                "First leave"
        );

        assertTrue(service.applyLeave(firstLeave));

        LeaveRequest secondLeave = new LeaveRequest(
                "OverlapTester",
                LeaveType.SICK_LEAVE,
                start.plusDays(1),
                end.plusDays(1),
                "Second leave"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.applyLeave(secondLeave)
        );
    }

    // 6. Approve Leave
    @Test
    void testApproveLeave() throws Exception {

        LeaveRequest leave = new LeaveRequest(
                "ApprovalTester",
                LeaveType.CASUAL_LEAVE,
                LocalDate.now().plusDays(30),
                LocalDate.now().plusDays(31),
                "Approval testing"
        );

        assertTrue(service.applyLeave(leave));

        List<LeaveRequest> leaves =
                service.getEmployeeLeaves("ApprovalTester");

        assertFalse(leaves.isEmpty());

        long id = leaves.get(0).getId();

        assertTrue(service.approveLeave(id));
    }

    // 7. Reject Leave
    @Test
    void testRejectLeave() throws Exception {

        LeaveRequest leave = new LeaveRequest(
                "RejectionTester",
                LeaveType.SICK_LEAVE,
                LocalDate.now().plusDays(40),
                LocalDate.now().plusDays(41),
                "Rejection testing"
        );

        assertTrue(service.applyLeave(leave));

        List<LeaveRequest> leaves =
                service.getEmployeeLeaves("RejectionTester");

        assertFalse(leaves.isEmpty());

        long id = leaves.get(0).getId();

        assertTrue(service.rejectLeave(id));
    }

// 8. Empty Leave List
    @Test
    void testEmptyLeaveList() throws Exception {

        List<LeaveRequest> leaves =
                service.getEmployeeLeaves(
                        "EmployeeWithNoLeaves_12345"
                );

        assertTrue(leaves.isEmpty());
    }
}