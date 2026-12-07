
package com.nexora.leavemanagement.service;

import com.nexora.leavemanagement.model.User;
import com.nexora.leavemanagement.repository.UserRepository;
import com.nexora.leavemanagement.util.PasswordUtil;

import java.sql.SQLException;

public class AuthService {

    private final UserRepository repository =
            new UserRepository();

    public User login(
            String username, char[] password)
            throws SQLException {

        if (username == null
                || username.isBlank()
                || password == null
                || password.length == 0) {

            throw new IllegalArgumentException(
                    "Username and password are required.");
        }

        User user = repository.findByUsername(
                username.trim());

        if (user == null
                || !PasswordUtil.verify(
                        password, user.getPasswordHash())) {

            throw new IllegalArgumentException(
                    "Invalid username or password.");
        }

        return user;
    }

    public boolean registerEmployee(
            String username, char[] password)
            throws SQLException {

        if (username == null) {
            throw new IllegalArgumentException(
                    "Username is required.");
        }

        String cleanUsername = username.trim();

        if (!cleanUsername.matches(
                "[\\p{L} .'-]{2,100}")) {

            throw new IllegalArgumentException(
                    "Enter a valid employee username.");
        }

        if (password == null
                || password.length < 8
                || password.length > 128) {

            throw new IllegalArgumentException(
                    "Password must contain 8 to 128 characters.");
        }

        if (repository.findByUsername(
                cleanUsername) != null) {

            throw new IllegalArgumentException(
                    "Username already exists.");
        }

        String hash = PasswordUtil.hash(password);

        return repository.saveUser(
                cleanUsername,
                hash,
                "EMPLOYEE");
    }
}
