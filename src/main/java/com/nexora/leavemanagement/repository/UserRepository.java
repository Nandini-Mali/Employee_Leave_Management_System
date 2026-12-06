package com.nexora.leavemanagement.repository;

import com.nexora.leavemanagement.database.DatabaseConnection;
import com.nexora.leavemanagement.model.User;

import java.sql.*;

public class UserRepository {

    public User findByUsername(String username)
            throws SQLException {

        String sql = """
                SELECT * FROM users
                WHERE LOWER(username) = LOWER(?)
                """;

        try (Connection con =
                     DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new User(
                            rs.getLong("id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getString("role"));
                }
            }
        }

        return null;
    }

    public boolean saveUser(
            String username,
            String passwordHash,
            String role) throws SQLException {

        String sql = """
                INSERT INTO users(username, password_hash, role)
                VALUES (?, ?, ?)
                """;

        try (Connection con =
                     DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setString(3, role);

            return ps.executeUpdate() == 1;
        }
    }
}
