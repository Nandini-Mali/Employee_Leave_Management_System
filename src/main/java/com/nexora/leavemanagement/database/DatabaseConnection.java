package com.nexora.leavemanagement.database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {

    private static final String URL =
            "jdbc:h2:./data/leave_management_db";

    private static final String USER = "sa";
    private static final String PASSWORD = "";

    private DatabaseConnection() {
    }

    public static Connection getConnection()
            throws SQLException {

        try {
            Files.createDirectories(Path.of("data"));
        } catch (IOException e) {
            throw new SQLException(
                    "Unable to create database directory.", e);
        }

        return DriverManager.getConnection(
                URL, USER, PASSWORD);
    }
}
