package com.library;

import com.library.db.ConnectionManager;
import com.library.db.DatabaseInitializer;
import com.library.service.BusinessLogic;
import com.library.service.PerformanceEvaluator;
import com.library.service.TransactionService;

import java.util.Scanner;

public class MainApp {

    public static void main(String[] args) {

        DatabaseInitializer.initialize();

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("\n===== LIBRARY MENU =====");
            System.out.println("1. Add Member");
            System.out.println("2. Add Book");
            System.out.println("3. Process Loan");
            System.out.println("4. Show Active Loans");
            System.out.println("5. Run Benchmark");
            System.out.println("6. Exit");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1 -> {
                    System.out.print("Name: ");
                    String name = sc.nextLine();

                    System.out.print("Email: ");
                    String email = sc.nextLine();

                    BusinessLogic.addMember(name, email);
                }

                case 2 -> {
                    System.out.print("Title: ");
                    String title = sc.nextLine();

                    System.out.print("Author: ");
                    String author = sc.nextLine();

                    System.out.print("ISBN: ");
                    String isbn = sc.nextLine();

                    BusinessLogic.addBook(title, author, isbn);
                }

                case 3 -> {
                    System.out.print("Member ID: ");
                    int memberId = sc.nextInt();

                    System.out.print("Book ID: ");
                    int bookId = sc.nextInt();

                    TransactionService.processLoan(memberId, bookId);
                }

                case 4 -> BusinessLogic.showActiveLoans();

                case 5 -> PerformanceEvaluator.compareInsertStrategies(1000);

                case 6 -> {
                    ConnectionManager.shutdown();
                    System.exit(0);
                }
            }
        }
    }
}
