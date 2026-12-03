package com.nexora.leavemanagement.service;

import com.nexora.leavemanagement.model.*;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LeaveServiceTest {

    @Test
    void testInvalidEmployeeName() {

        LeaveService service = new LeaveService();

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

        LeaveService service = new LeaveService();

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

    @Test
    void testMissingReason() {

        LeaveService service = new LeaveService();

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
}