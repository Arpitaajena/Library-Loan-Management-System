package com.library.connection;

import java.sql.*;

/**
 * Manages Derby embedded database connections and schema initialization.
 */
public class ConnectionManager {

    private static final String DB_URL_CREATE = "jdbc:derby:librarydb;create=true";
    private static final String DB_URL        = "jdbc:derby:librarydb";
    private static final String SHUTDOWN_URL  = "jdbc:derby:librarydb;shutdown=true";

    private static Connection connection;

    /** Returns a singleton Connection (auto-commit disabled). */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL_CREATE);
            connection.setAutoCommit(false);
            initSchema();
        }
        return connection;
    }

    // -----------------------------------------------------------------------
    // Schema bootstrap
    // -----------------------------------------------------------------------
    private static void initSchema() throws SQLException {
        try (Statement st = connection.createStatement()) {

            // Members
            if (!tableExists("MEMBERS")) {
                st.executeUpdate("""
                    CREATE TABLE Members (
                        MemberID   INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
                        Name       VARCHAR(100) NOT NULL,
                        Email      VARCHAR(150) UNIQUE NOT NULL,
                        Phone      VARCHAR(20),
                        ActiveLoans INT DEFAULT 0,
                        JoinedDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )""");
            }

            // Books
            if (!tableExists("BOOKS")) {
                st.executeUpdate("""
                    CREATE TABLE Books (
                        BookID      INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
                        Title       VARCHAR(200) NOT NULL,
                        Author      VARCHAR(100),
                        ISBN        VARCHAR(20) UNIQUE NOT NULL,
                        Available   BOOLEAN DEFAULT TRUE,
                        AddedDate   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )""");
                st.executeUpdate("CREATE INDEX idx_books_isbn ON Books(ISBN)");
            }

            // Loans
            if (!tableExists("LOANS")) {
                st.executeUpdate("""
                    CREATE TABLE Loans (
                        LoanID      INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
                        MemberID    INT NOT NULL REFERENCES Members(MemberID),
                        BookID      INT NOT NULL REFERENCES Books(BookID),
                        LoanDate    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        DueDate     TIMESTAMP,
                        ReturnDate  TIMESTAMP,
                        Status      VARCHAR(20) DEFAULT 'ACTIVE'
                    )""");
                st.executeUpdate("CREATE INDEX idx_loans_member   ON Loans(MemberID)");
                st.executeUpdate("CREATE INDEX idx_loans_return   ON Loans(ReturnDate)");
            }

            connection.commit();
            System.out.println("[DB] Schema ready.");
        }
    }

    private static boolean tableExists(String tableName) throws SQLException {
        DatabaseMetaData meta = connection.getMetaData();
        try (ResultSet rs = meta.getTables(null, "APP", tableName, new String[]{"TABLE"})) {
            return rs.next();
        }
    }

    /** Gracefully shuts down the embedded Derby database. */
    public static void shutdown() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
            DriverManager.getConnection(SHUTDOWN_URL);
        } catch (SQLException e) {
            // Derby always throws SQLState 08006 on clean shutdown — that's expected
            if (!"08006".equals(e.getSQLState()) && !"XJ015".equals(e.getSQLState())) {
                System.err.println("[DB] Unexpected shutdown error: " + e.getMessage());
            } else {
                System.out.println("[DB] Derby shut down cleanly.");
            }
        }
    }
}
