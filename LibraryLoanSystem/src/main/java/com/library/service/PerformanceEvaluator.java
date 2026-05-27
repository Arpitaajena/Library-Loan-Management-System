package com.library.service;

import com.library.db.ConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class PerformanceEvaluator {

    public static void compareInsertStrategies(int records) {

        individualInsert(records);
        batchInsert(records);
    }

    private static void individualInsert(int records) {

        String sql = "INSERT INTO Members(name, email) VALUES (?, ?)";

        long start = System.nanoTime();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < records; i++) {
                ps.setString(1, "User" + i);
                ps.setString(2, "user" + i + "@mail.com");
                ps.executeUpdate();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        long end = System.nanoTime();

        System.out.println("Individual Insert Time: " + ((end - start)/1_000_000) + " ms");
    }

    private static void batchInsert(int records) {

        String sql = "INSERT INTO Members(name, email) VALUES (?, ?)";

        long start = System.nanoTime();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < records; i++) {
                ps.setString(1, "BatchUser" + i);
                ps.setString(2, "batch" + i + "@mail.com");
                ps.addBatch();
            }

            ps.executeBatch();

        } catch (Exception e) {
            e.printStackTrace();
        }

        long end = System.nanoTime();

        System.out.println("Batch Insert Time: " + ((end - start)/1_000_000) + " ms");
    }
}
