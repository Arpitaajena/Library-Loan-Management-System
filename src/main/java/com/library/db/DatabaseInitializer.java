package com.library.db;

import java.sql.Connection;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initialize() {

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("""
                CREATE TABLE Members (
                    member_id INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
                    name VARCHAR(100),
                    email VARCHAR(100) UNIQUE,
                    active_loans INT DEFAULT 0
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE Books (
                    book_id INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
                    title VARCHAR(200),
                    author VARCHAR(100),
                    isbn VARCHAR(30) UNIQUE,
                    available BOOLEAN DEFAULT TRUE
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE Loans (
                    loan_id INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
                    member_id INT,
                    book_id INT,
                    loan_date DATE,
                    return_date DATE,
                    FOREIGN KEY (member_id) REFERENCES Members(member_id),
                    FOREIGN KEY (book_id) REFERENCES Books(book_id)
                )
            """);

            stmt.executeUpdate("CREATE INDEX idx_isbn ON Books(isbn)");
            stmt.executeUpdate("CREATE INDEX idx_member ON Loans(member_id)");
            stmt.executeUpdate("CREATE INDEX idx_return ON Loans(return_date)");

            System.out.println("Database initialized.");

        } catch (Exception e) {
            System.out.println("Database may already exist.");
        }
    }
}
