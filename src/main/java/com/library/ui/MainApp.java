package com.library.ui;

import com.library.benchmark.PerformanceEvaluator;
import com.library.business.BusinessLogic;
import com.library.connection.ConnectionManager;
import com.library.transaction.TransactionService;

import java.sql.SQLException;
import java.util.Scanner;

/**
 * Entry point – menu-driven CLI for the Library Loan Management System.
 */
public class MainApp {

    public static void main(String[] args) {
        try {
            BusinessLogic.seedData();
        } catch (SQLException e) {
            System.err.println("Seed error: " + e.getMessage());
        }

        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1"  -> registerMember(sc);
                    case "2"  -> addBook(sc);
                    case "3"  -> processLoan(sc);
                    case "4"  -> processReturn(sc);
                    case "5"  -> BusinessLogic.listActiveLoans();
                    case "6"  -> BusinessLogic.listOverdueBooks();
                    case "7"  -> BusinessLogic.listMembers();
                    case "8"  -> BusinessLogic.listBooks();
                    case "9"  -> PerformanceEvaluator.runAll();
                    case "10" -> demoConstraintViolation(sc);
                    case "0"  -> running = false;
                    default   -> System.out.println("Invalid option.");
                }
            } catch (SQLException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }

        sc.close();
        ConnectionManager.shutdown();
        System.out.println("Goodbye!");
    }

    // -----------------------------------------------------------------------
    private static void printMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("   Library Loan Management System");
        System.out.println("=".repeat(50));
        System.out.println(" 1. Register Member");
        System.out.println(" 2. Add Book");
        System.out.println(" 3. Process Loan");
        System.out.println(" 4. Process Return");
        System.out.println(" 5. List Active Loans");
        System.out.println(" 6. List Overdue Books");
        System.out.println(" 7. List Members");
        System.out.println(" 8. List Books");
        System.out.println(" 9. Run Performance Benchmarks");
        System.out.println("10. Demo Constraint Violation (Rollback)");
        System.out.println(" 0. Exit");
        System.out.print("Enter choice: ");
    }

    private static void registerMember(Scanner sc) throws SQLException {
        System.out.print("Name  : "); String name  = sc.nextLine();
        System.out.print("Email : "); String email = sc.nextLine();
        System.out.print("Phone : "); String phone = sc.nextLine();
        int id = BusinessLogic.registerMember(name, email, phone);
        System.out.println("Member registered with ID: " + id);
    }

    private static void addBook(Scanner sc) throws SQLException {
        System.out.print("Title  : "); String title  = sc.nextLine();
        System.out.print("Author : "); String author = sc.nextLine();
        System.out.print("ISBN   : "); String isbn   = sc.nextLine();
        int id = BusinessLogic.addBook(title, author, isbn);
        System.out.println("Book added with ID: " + id);
    }

    private static void processLoan(Scanner sc) {
        System.out.print("Book ID   : "); int bookId   = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Member ID : "); int memberId = Integer.parseInt(sc.nextLine().trim());
        TransactionService.processLoan(bookId, memberId);
    }

    private static void processReturn(Scanner sc) {
        System.out.print("Loan ID : "); int loanId = Integer.parseInt(sc.nextLine().trim());
        TransactionService.processReturn(loanId);
    }

    private static void demoConstraintViolation(Scanner sc) {
        System.out.print("Enter an existing ISBN to trigger duplicate constraint: ");
        String isbn = sc.nextLine().trim();
        TransactionService.demonstrateConstraintViolation(isbn);
    }
}
