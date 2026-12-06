package com.nexora.leavemanagement.service;

import com.nexora.leavemanagement.model.User;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private final AuthService service =
            new AuthService();

    private String uniqueUsername() {

        return "Employee"
                + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .replaceAll("[0-9]", "a");
    }

    @Test
    void testEmployeeRegistrationAndLogin()
            throws Exception {

        String username = uniqueUsername();

        char[] password =
                "Employee123!".toCharArray();

        assertTrue(
                service.registerEmployee(
                        username, password)
        );

        User user = service.login(
                username, password);

        assertNotNull(user);

        assertEquals(
                username, user.getUsername());

        assertEquals(
                "EMPLOYEE", user.getRole());
    }

    @Test
    void testDuplicateRegistration()
            throws Exception {

        String username = uniqueUsername();

        char[] password =
                "Employee123!".toCharArray();

        assertTrue(
                service.registerEmployee(
                        username, password)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerEmployee(
                        username, password)
        );
    }

    @Test
    void testInvalidPassword() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.login(
                        "manager",
                        "WrongPassword123!".toCharArray()
                )
        );
    }
}
