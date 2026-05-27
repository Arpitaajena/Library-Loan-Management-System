package com.library.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionManager {

    private static final String URL = "jdbc:derby:libraryDB;create=true";

    static {
        try {
            Class.forName("org.apache.derby.jdbc.EmbeddedDriver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void shutdown() {
        try {
            DriverManager.getConnection("jdbc:derby:libraryDB;shutdown=true");
        } catch (SQLException ignored) {
            System.out.println("Derby shutdown successfully.");
        }
    }
}
