package com.library.service;

import com.library.db.ConnectionManager;

import java.sql.*;

public class TransactionService {

    public static void processLoan(int memberId, int bookId) {

        String checkBook = "SELECT available FROM Books WHERE book_id = ?";
        String updateBook = "UPDATE Books SET available = false WHERE book_id = ?";
        String insertLoan = "INSERT INTO Loans(member_id, book_id, loan_date) VALUES (?, ?, CURRENT_DATE)";
        String updateMember = "UPDATE Members SET active_loans = active_loans + 1 WHERE member_id = ?";

        try (Connection conn = ConnectionManager.getConnection()) {

            conn.setAutoCommit(false);

            try (
                PreparedStatement psCheck = conn.prepareStatement(checkBook);
                PreparedStatement psUpdateBook = conn.prepareStatement(updateBook);
                PreparedStatement psInsertLoan = conn.prepareStatement(insertLoan);
                PreparedStatement psUpdateMember = conn.prepareStatement(updateMember)
            ) {

                psCheck.setInt(1, bookId);
                ResultSet rs = psCheck.executeQuery();

                if (rs.next() && !rs.getBoolean("available")) {
                    throw new SQLException("Book unavailable.");
                }

                psUpdateBook.setInt(1, bookId);
                psUpdateBook.executeUpdate();

                conn.setSavepoint();

                psInsertLoan.setInt(1, memberId);
                psInsertLoan.setInt(2, bookId);
                psInsertLoan.executeUpdate();

                psUpdateMember.setInt(1, memberId);
                psUpdateMember.executeUpdate();

                conn.commit();
                System.out.println("Loan processed successfully.");

            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Transaction rolled back.");
                e.printStackTrace();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
