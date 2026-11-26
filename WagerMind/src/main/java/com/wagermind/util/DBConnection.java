package com.wagermind.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Database configuration
    private static final String URL =
            "jdbc:postgresql://localhost:5432/wagermind";

    private static final String USERNAME = "postgres";

    // Change this to your PostgreSQL password
    private static final String PASSWORD = "12345";

    // Load PostgreSQL JDBC Driver
    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                    "PostgreSQL JDBC Driver not found. "
                    + "Please add PostgreSQL JDBC JAR to the project."
            );
        }
    }

    // Private constructor prevents object creation
    private DBConnection() {
    }

    // Establish database connection
    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
                URL,
                USERNAME,
                PASSWORD
        );
    }

    // Test database connection
    public static boolean testConnection() {

        try (Connection connection = getConnection()) {

            return connection != null && !connection.isClosed();

        } catch (SQLException e) {

            System.err.println(
                    "Database connection failed: " + e.getMessage()
            );

            return false;
        }
    }
}