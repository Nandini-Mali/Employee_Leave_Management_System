package com.nexora.leavemanagement;

import com.nexora.leavemanagement.database.DatabaseInitializer;

public class Main {
	public static void main(String[] args) {

        System.out.println("Employee Leave Management System Started!");

        DatabaseInitializer.initializeDatabase();

    }
}
