package com.nexora.leavemanagement.service;

import com.nexora.leavemanagement.model.LeaveRequest;
import com.nexora.leavemanagement.model.LeaveType;
import com.nexora.leavemanagement.model.LeaveStatus;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class LeaveServiceTest {

    private final LeaveService service =
            new LeaveService();

    private String uniqueName() {

        return "Tester"
                + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .replaceAll("[0-9]", "a");
    }

    @Test
    void testValidLeaveRequest() throws Exception {

        LeaveRequest leave = new LeaveRequest(
                uniqueName(),
                LeaveType.CASUAL_LEAVE,
                LocalDate.now().plusDays(10),
                LocalDate.now().plusDays(11),
                "Personal work"
        );

        assertTrue(service.applyLeave(leave));
    }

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

    @Test
    void testInvalidDateRange() {

        LeaveRequest leave = new LeaveRequest(
                uniqueName(),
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

    @Test
    void testMissingReason() {

        LeaveRequest leave = new LeaveRequest(
                uniqueName(),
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

    @Test
    void testOverlappingLeave() throws Exception {

        String name = uniqueName();

        LocalDate start =
                LocalDate.now().plusDays(20);

        LocalDate end = start.plusDays(2);

        LeaveRequest first = new LeaveRequest(
                name,
                LeaveType.CASUAL_LEAVE,
                start,
                end,
                "First leave"
        );

        assertTrue(service.applyLeave(first));

        LeaveRequest second = new LeaveRequest(
                name,
                LeaveType.SICK_LEAVE,
                start.plusDays(1),
                end.plusDays(1),
                "Second leave"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.applyLeave(second)
        );
    }

    @Test
    void testApproveLeave() throws Exception {

        String name = uniqueName();

        LeaveRequest leave = new LeaveRequest(
                name,
                LeaveType.CASUAL_LEAVE,
                LocalDate.now().plusDays(30),
                LocalDate.now().plusDays(31),
                "Approval testing"
        );

        assertTrue(service.applyLeave(leave));

        long id = service.getEmployeeLeaves(name)
                .get(0).getId();

        assertTrue(service.approveLeave(id));

        assertFalse(service.approveLeave(id));

        assertEquals(
                LeaveStatus.APPROVED,
                service.getEmployeeLeaves(name)
                        .get(0).getStatus()
        );
    }

    @Test
    void testRejectLeave() throws Exception {

        String name = uniqueName();

        LeaveRequest leave = new LeaveRequest(
                name,
                LeaveType.SICK_LEAVE,
                LocalDate.now().plusDays(40),
                LocalDate.now().plusDays(41),
                "Rejection testing"
        );

        assertTrue(service.applyLeave(leave));

        long id = service.getEmployeeLeaves(name)
                .get(0).getId();

        assertTrue(service.rejectLeave(id));

        assertEquals(
                LeaveStatus.REJECTED,
                service.getEmployeeLeaves(name)
                        .get(0).getStatus()
        );
    }

    @Test
    void testEmptyLeaveList() throws Exception {

        assertTrue(
                service.getEmployeeLeaves(uniqueName()).isEmpty()
        );
    }
}
