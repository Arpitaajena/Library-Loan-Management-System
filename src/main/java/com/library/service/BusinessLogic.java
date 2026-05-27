package com.library.service;

import com.library.db.ConnectionManager;

import java.sql.*;

public class BusinessLogic {

    public static void addMember(String name, String email) {

        String sql = "INSERT INTO Members(name, email) VALUES (?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.executeUpdate();

            System.out.println("Member added.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void addBook(String title, String author, String isbn) {

        String sql = "INSERT INTO Books(title, author, isbn) VALUES (?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, isbn);
            ps.executeUpdate();

            System.out.println("Book added.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void showActiveLoans() {

        String sql = """
                SELECT l.loan_id, m.name, b.title
                FROM Loans l
                JOIN Members m ON l.member_id = m.member_id
                JOIN Books b ON l.book_id = b.book_id
                WHERE l.return_date IS NULL
                """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("loan_id") + " | " +
                        rs.getString("name") + " | " +
                        rs.getString("title")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
