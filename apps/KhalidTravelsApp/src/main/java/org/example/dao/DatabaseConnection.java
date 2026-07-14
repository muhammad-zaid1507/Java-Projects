package org.example.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // Change these if your MySQL setup is different
    private static final String URL = "jdbc:mysql://localhost:3306/khalid_travels";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Zaid1507@";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}