package com.nexora.leavemanagement.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

	public class DatabaseInitializer {

	    public static void initializeDatabase() {

	        String sql = """
	                CREATE TABLE IF NOT EXISTS leave_requests (
	                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
	                    employee_name VARCHAR(100) NOT NULL,
	                    leave_type VARCHAR(30) NOT NULL,
	                    start_date DATE NOT NULL,
	                    end_date DATE NOT NULL,
	                    reason VARCHAR(500) NOT NULL,
	                    status VARCHAR(20) DEFAULT 'PENDING'
	                )
	                """;

	        try (Connection connection = DatabaseConnection.getConnection();
	             Statement statement = connection.createStatement()) {

	            statement.execute(sql);
	            System.out.println("Database initialized successfully!");

	        } catch (SQLException e) {
	            System.out.println("Database initialization failed: "
	                    + e.getMessage());
	        }
	    }
	}

