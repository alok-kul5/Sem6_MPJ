package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConnection - Manages MySQL database connections using JDBC
 * Demonstrates Singleton pattern for connection management
 */
public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/procurement_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    
    private static Connection connection = null;

    // Private constructor to prevent instantiation
    private DatabaseConnection() {}

    /**
     * Get database connection (Singleton pattern)
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Load MySQL JDBC driver
                Class.forName("com.mysql.cj.jdbc.Driver");
                
                // Establish connection
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✓ Database connected successfully!");
            }
            return connection;
        } catch (ClassNotFoundException e) {
            System.err.println("✗ MySQL JDBC Driver not found!");
            System.err.println("Add mysql-connector-java to your project dependencies.");
            e.printStackTrace();
            return null;
        } catch (SQLException e) {
            System.err.println("✗ Database connection failed!");
            System.err.println("Make sure MySQL is running and procurement_db database exists.");
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Close the database connection
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("✗ Error closing database connection.");
            e.printStackTrace();
        }
    }

    /**
     * Test the database connection
     */
    public static boolean testConnection() {
        Connection conn = getConnection();
        return conn != null;
    }
}
