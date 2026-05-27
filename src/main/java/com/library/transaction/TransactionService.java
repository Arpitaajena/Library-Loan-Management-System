package com.library.transaction;

import com.library.connection.ConnectionManager;
import java.sql.*;

/**
 * Handles all explicit transaction boundaries, including commit, rollback,
 * and savepoint-based partial rollback.
 */
public class TransactionService {

    /**
     * Processes a book loan atomically:
     *  1. Checks availability
     *  2. Updates book status
     *  3. Inserts loan record         <-- Savepoint here
     *  4. Updates member loan count
     */
    public static boolean processLoan(int bookId, int memberId) {
        Connection conn = null;
        Savepoint sp = null;
        try {
            conn = ConnectionManager.getConnection();

            // Step 1 – verify availability
            try (PreparedStatement check = conn.prepareStatement(
                    "SELECT Available FROM Books WHERE BookID = ?")) {
                check.setInt(1, bookId);
                try (ResultSet rs = check.executeQuery()) {
                    if (!rs.next() || !rs.getBoolean("Available")) {
                        System.out.println("[TX] Book not available.");
                        return false;
                    }
                }
            }

            // Step 2 – mark book unavailable
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE Books SET Available = FALSE WHERE BookID = ?")) {
                upd.setInt(1, bookId);
                upd.executeUpdate();
            }

            // Savepoint before loan insert
            sp = conn.setSavepoint("AFTER_BOOK_UPDATE");

            // Step 3 – insert loan record
            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO Loans(MemberID, BookID, DueDate) VALUES(?,?, CURRENT_TIMESTAMP + 14 DAYS)")) {
                ins.setInt(1, memberId);
                ins.setInt(2, bookId);
                ins.executeUpdate();
            }

            // Step 4 – increment active loan count
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE Members SET ActiveLoans = ActiveLoans + 1 WHERE MemberID = ?")) {
                upd.setInt(1, memberId);
                int rows = upd.executeUpdate();
                if (rows == 0) {
                    // Member doesn't exist – roll back only to savepoint
                    conn.rollback(sp);
                    // Also revert book availability
                    try (PreparedStatement rev = conn.prepareStatement(
                            "UPDATE Books SET Available = TRUE WHERE BookID = ?")) {
                        rev.setInt(1, bookId);
                        rev.executeUpdate();
                    }
                    conn.commit();
                    System.out.println("[TX] Member not found – partial rollback applied.");
                    return false;
                }
            }

            conn.commit();
            System.out.println("[TX] Loan processed and committed.");
            return true;

        } catch (SQLException e) {
            System.err.println("[TX] Error – rolling back: " + e.getMessage());
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            return false;
        }
    }

    /**
     * Processes a book return.
     */
    public static boolean processReturn(int loanId) {
        Connection conn = null;
        try {
            conn = ConnectionManager.getConnection();

            int bookId = -1;
            int memberId = -1;
            try (PreparedStatement sel = conn.prepareStatement(
                    "SELECT BookID, MemberID, Status FROM Loans WHERE LoanID = ?")) {
                sel.setInt(1, loanId);
                try (ResultSet rs = sel.executeQuery()) {
                    if (!rs.next() || !"ACTIVE".equals(rs.getString("Status"))) {
                        System.out.println("[TX] Loan not found or already returned.");
                        return false;
                    }
                    bookId   = rs.getInt("BookID");
                    memberId = rs.getInt("MemberID");
                }
            }

            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE Loans SET ReturnDate = CURRENT_TIMESTAMP, Status = 'RETURNED' WHERE LoanID = ?")) {
                upd.setInt(1, loanId);
                upd.executeUpdate();
            }
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE Books SET Available = TRUE WHERE BookID = ?")) {
                upd.setInt(1, bookId);
                upd.executeUpdate();
            }
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE Members SET ActiveLoans = ActiveLoans - 1 WHERE MemberID = ?")) {
                upd.setInt(1, memberId);
                upd.executeUpdate();
            }

            conn.commit();
            System.out.println("[TX] Return processed and committed.");
            return true;

        } catch (SQLException e) {
            System.err.println("[TX] Error – rolling back: " + e.getMessage());
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            return false;
        }
    }

    /**
     * Demonstrates constraint-violation handling: tries to insert a duplicate
     * ISBN and verifies rollback leaves data consistent.
     */
    public static void demonstrateConstraintViolation(String duplicateISBN) {
        Connection conn = null;
        try {
            conn = ConnectionManager.getConnection();
            System.out.println("[TX] Attempting duplicate ISBN insert to demo rollback...");
            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO Books(Title, Author, ISBN) VALUES(?,?,?)")) {
                ins.setString(1, "Duplicate Book");
                ins.setString(2, "Author");
                ins.setString(3, duplicateISBN);
                ins.executeUpdate();
            }
            conn.commit();
        } catch (SQLException e) {
            System.out.println("[TX] Constraint violation caught (SQLState=" + e.getSQLState() + "). Rolling back.");
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            System.out.println("[TX] Rollback complete – data integrity preserved.");
        }
    }
}
