package com.library.business;

import com.library.connection.ConnectionManager;
import java.sql.*;

/**
 * CRUD operations for Members and Books, plus loan queries.
 * All data-modifying methods use PreparedStatement and explicit commit.
 */
public class BusinessLogic {

    // -----------------------------------------------------------------------
    // Members
    // -----------------------------------------------------------------------
    public static int registerMember(String name, String email, String phone) throws SQLException {
        Connection conn = ConnectionManager.getConnection();
        try (PreparedStatement ins = conn.prepareStatement(
                "INSERT INTO Members(Name, Email, Phone) VALUES(?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ins.setString(1, name);
            ins.setString(2, email);
            ins.setString(3, phone);
            ins.executeUpdate();
            conn.commit();
            try (ResultSet keys = ins.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    // -----------------------------------------------------------------------
    // Books
    // -----------------------------------------------------------------------
    public static int addBook(String title, String author, String isbn) throws SQLException {
        Connection conn = ConnectionManager.getConnection();
        try (PreparedStatement ins = conn.prepareStatement(
                "INSERT INTO Books(Title, Author, ISBN) VALUES(?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ins.setString(1, title);
            ins.setString(2, author);
            ins.setString(3, isbn);
            ins.executeUpdate();
            conn.commit();
            try (ResultSet keys = ins.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    // -----------------------------------------------------------------------
    // Queries
    // -----------------------------------------------------------------------
    public static void listActiveLoans() throws SQLException {
        String sql = """
            SELECT l.LoanID, m.Name, b.Title, l.LoanDate, l.DueDate
            FROM   Loans l
            JOIN   Members m ON l.MemberID = m.MemberID
            JOIN   Books   b ON l.BookID   = b.BookID
            WHERE  l.Status = 'ACTIVE'
            ORDER  BY l.LoanDate DESC
            """;
        try (Statement st = ConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.printf("%-8s %-20s %-35s %-25s %-25s%n",
                              "LoanID","Member","Book","Loan Date","Due Date");
            System.out.println("-".repeat(120));
            while (rs.next()) {
                System.out.printf("%-8d %-20s %-35s %-25s %-25s%n",
                    rs.getInt("LoanID"), rs.getString("Name"),
                    rs.getString("Title"), rs.getTimestamp("LoanDate"),
                    rs.getTimestamp("DueDate"));
            }
        }
    }

    public static void listOverdueBooks() throws SQLException {
        String sql = """
            SELECT l.LoanID, m.Name, b.Title, l.DueDate
            FROM   Loans l
            JOIN   Members m ON l.MemberID = m.MemberID
            JOIN   Books   b ON l.BookID   = b.BookID
            WHERE  l.Status = 'ACTIVE' AND l.DueDate < CURRENT_TIMESTAMP
            ORDER  BY l.DueDate ASC
            """;
        try (Statement st = ConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.printf("%-8s %-20s %-35s %-25s%n","LoanID","Member","Book","Due Date");
            System.out.println("-".repeat(90));
            while (rs.next()) {
                System.out.printf("%-8d %-20s %-35s %-25s%n",
                    rs.getInt("LoanID"), rs.getString("Name"),
                    rs.getString("Title"), rs.getTimestamp("DueDate"));
            }
        }
    }

    public static void listMembers() throws SQLException {
        try (Statement st = ConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT MemberID, Name, Email, ActiveLoans FROM Members ORDER BY MemberID")) {
            System.out.printf("%-8s %-25s %-35s %-12s%n","ID","Name","Email","ActiveLoans");
            System.out.println("-".repeat(82));
            while (rs.next()) {
                System.out.printf("%-8d %-25s %-35s %-12d%n",
                    rs.getInt("MemberID"), rs.getString("Name"),
                    rs.getString("Email"), rs.getInt("ActiveLoans"));
            }
        }
    }

    public static void listBooks() throws SQLException {
        try (Statement st = ConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT BookID, Title, Author, ISBN, Available FROM Books ORDER BY BookID")) {
            System.out.printf("%-6s %-40s %-25s %-18s %-10s%n","ID","Title","Author","ISBN","Available");
            System.out.println("-".repeat(100));
            while (rs.next()) {
                System.out.printf("%-6d %-40s %-25s %-18s %-10s%n",
                    rs.getInt("BookID"), rs.getString("Title"),
                    rs.getString("Author"), rs.getString("ISBN"),
                    rs.getBoolean("Available") ? "Yes" : "No");
            }
        }
    }

    /** Seeds sample data for demo / benchmarks if tables are empty. */
    public static void seedData() throws SQLException {
        Connection conn = ConnectionManager.getConnection();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Members")) {
            rs.next();
            if (rs.getInt(1) > 0) return; // already seeded
        }
        // Seed members
        registerMember("Alice Johnson",   "alice@example.com",   "9001001001");
        registerMember("Bob Smith",       "bob@example.com",     "9002002002");
        registerMember("Carol Williams",  "carol@example.com",   "9003003003");
        // Seed books
        addBook("Clean Code",                    "Robert C. Martin", "978-0132350884");
        addBook("The Pragmatic Programmer",      "Hunt & Thomas",    "978-0135957059");
        addBook("Design Patterns",               "GoF",              "978-0201633610");
        addBook("Effective Java",                "Joshua Bloch",     "978-0134685991");
        addBook("Introduction to Algorithms",   "CLRS",             "978-0262033848");
        System.out.println("[DB] Seed data inserted.");
    }
}
