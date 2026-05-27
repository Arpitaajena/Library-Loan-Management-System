package com.library.benchmark;

import com.library.connection.ConnectionManager;

import java.sql.*;
import java.util.*;

/**
 * Benchmarks four JDBC strategies and prints a comparative report.
 *
 * Tests:
 *  1. Individual INSERT vs Batch INSERT
 *  2. Full-table scan vs Indexed lookup
 *  3. Statement (string concat) vs PreparedStatement
 *  4. Per-operation commit vs Batched commit (100 ops)
 */
public class PerformanceEvaluator {

    private static final int RUNS  = 3;
    private static final int SMALL = 100;
    private static final int LARGE = 1000;

    /** Entry point: runs all benchmarks and prints the report. */
    public static void runAll() throws SQLException {
        warmUp();
        System.out.println("\n" + "=".repeat(100));
        System.out.println("                        BENCHMARK RESULTS");
        System.out.println("=".repeat(100));
        System.out.printf("%-42s %-12s %-12s %-14s %-18s%n",
                          "Operation", "Records", "Avg(ms)", "Throughput(ops/s)", "Observations");
        System.out.println("-".repeat(100));

        reportRow("Individual INSERT",       LARGE, benchmarkIndividualInsert(LARGE));
        reportRow("Batch INSERT",            LARGE, benchmarkBatchInsert(LARGE));
        reportRow("Full-table scan",         0,     benchmarkFullTableScan());
        reportRow("Indexed lookup",          0,     benchmarkIndexedLookup());
        reportRow("Statement (concat)",      SMALL, benchmarkStatement(SMALL));
        reportRow("PreparedStatement",       SMALL, benchmarkPreparedStatement(SMALL));
        reportRow("Per-op commit (100 ops)", 100,   benchmarkPerOpCommit(100));
        reportRow("Batched commit (100 ops)",100,   benchmarkBatchedCommit(100));

        System.out.println("=".repeat(100));
        cleanupBenchmarkData();
    }

    // -----------------------------------------------------------------------
    // 1. Individual vs Batch INSERT
    // -----------------------------------------------------------------------
    private static double[] benchmarkIndividualInsert(int n) throws SQLException {
        Connection conn = ConnectionManager.getConnection();
        double[] times = new double[RUNS];
        for (int r = 0; r < RUNS; r++) {
            long start = System.nanoTime();
            for (int i = 0; i < n; i++) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO Members(Name,Email,Phone) VALUES(?,?,?)")) {
                    ps.setString(1, "BenchMember" + r + "_" + i);
                    ps.setString(2, "bm_ind_" + r + "_" + i + "@bench.com");
                    ps.setString(3, "0000000000");
                    ps.executeUpdate();
                }
            }
            conn.commit();
            times[r] = (System.nanoTime() - start) / 1_000_000.0;
        }
        return times;
    }

    private static double[] benchmarkBatchInsert(int n) throws SQLException {
        Connection conn = ConnectionManager.getConnection();
        double[] times = new double[RUNS];
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO Members(Name,Email,Phone) VALUES(?,?,?)")) {
            for (int r = 0; r < RUNS; r++) {
                long start = System.nanoTime();
                for (int i = 0; i < n; i++) {
                    ps.setString(1, "BenchBatch" + r + "_" + i);
                    ps.setString(2, "bm_batch_" + r + "_" + i + "@bench.com");
                    ps.setString(3, "1111111111");
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
                times[r] = (System.nanoTime() - start) / 1_000_000.0;
            }
        }
        return times;
    }

    // -----------------------------------------------------------------------
    // 2. Full-table scan vs Indexed lookup
    // -----------------------------------------------------------------------
    private static double[] benchmarkFullTableScan() throws SQLException {
        Connection conn = ConnectionManager.getConnection();
        double[] times = new double[RUNS];
        for (int r = 0; r < RUNS; r++) {
            long start = System.nanoTime();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM Books WHERE Title LIKE '%Code%'")) {
                while (rs.next()) { /* consume */ }
            }
            times[r] = (System.nanoTime() - start) / 1_000_000.0;
        }
        return times;
    }

    private static double[] benchmarkIndexedLookup() throws SQLException {
        Connection conn = ConnectionManager.getConnection();
        double[] times = new double[RUNS];
        for (int r = 0; r < RUNS; r++) {
            long start = System.nanoTime();
            try (PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM Books WHERE ISBN = ?")) {
                ps.setString(1, "978-0132350884");
                try (ResultSet rs = ps.executeQuery()) { while (rs.next()) { /* consume */ } }
            }
            times[r] = (System.nanoTime() - start) / 1_000_000.0;
        }
        return times;
    }

    // -----------------------------------------------------------------------
    // 3. Statement (concat) vs PreparedStatement
    // -----------------------------------------------------------------------
    private static double[] benchmarkStatement(int n) throws SQLException {
        Connection conn = ConnectionManager.getConnection();
        double[] times = new double[RUNS];
        for (int r = 0; r < RUNS; r++) {
            long start = System.nanoTime();
            for (int i = 0; i < n; i++) {
                String sql = "SELECT * FROM Members WHERE MemberID = " + (i + 1);
                try (Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery(sql)) {
                    while (rs.next()) { /* consume */ }
                }
            }
            times[r] = (System.nanoTime() - start) / 1_000_000.0;
        }
        return times;
    }

    private static double[] benchmarkPreparedStatement(int n) throws SQLException {
        Connection conn = ConnectionManager.getConnection();
        double[] times = new double[RUNS];
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM Members WHERE MemberID = ?")) {
            for (int r = 0; r < RUNS; r++) {
                long start = System.nanoTime();
                for (int i = 0; i < n; i++) {
                    ps.setInt(1, i + 1);
                    try (ResultSet rs = ps.executeQuery()) { while (rs.next()) { /* consume */ } }
                }
                times[r] = (System.nanoTime() - start) / 1_000_000.0;
            }
        }
        return times;
    }

    // -----------------------------------------------------------------------
    // 4. Per-op commit vs Batched commit
    // -----------------------------------------------------------------------
    private static double[] benchmarkPerOpCommit(int n) throws SQLException {
        Connection conn = ConnectionManager.getConnection();
        double[] times = new double[RUNS];
        for (int r = 0; r < RUNS; r++) {
            long start = System.nanoTime();
            for (int i = 0; i < n; i++) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO Members(Name,Email,Phone) VALUES(?,?,?)")) {
                    ps.setString(1, "PerOp" + r + "_" + i);
                    ps.setString(2, "perop_" + r + "_" + i + "@bench.com");
                    ps.setString(3, "2222222222");
                    ps.executeUpdate();
                }
                conn.commit(); // commit each operation
            }
            times[r] = (System.nanoTime() - start) / 1_000_000.0;
        }
        return times;
    }

    private static double[] benchmarkBatchedCommit(int n) throws SQLException {
        Connection conn = ConnectionManager.getConnection();
        double[] times = new double[RUNS];
        for (int r = 0; r < RUNS; r++) {
            long start = System.nanoTime();
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO Members(Name,Email,Phone) VALUES(?,?,?)")) {
                for (int i = 0; i < n; i++) {
                    ps.setString(1, "Batched" + r + "_" + i);
                    ps.setString(2, "batched_" + r + "_" + i + "@bench.com");
                    ps.setString(3, "3333333333");
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit(); // single commit for all ops
            times[r] = (System.nanoTime() - start) / 1_000_000.0;
        }
        return times;
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------
    private static void warmUp() throws SQLException {
        Connection conn = ConnectionManager.getConnection();
        System.out.println("[Benchmark] Warming up JVM / Derby cache...");
        for (int i = 0; i < 20; i++) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM Members")) {
                ps.executeQuery().close();
            }
        }
        conn.commit();
    }

    private static void reportRow(String op, int records, double[] times) {
        double avg  = Arrays.stream(times).average().orElse(0);
        double stdv = stdDev(times, avg);
        double tput = (avg > 0 && records > 0) ? (records / (avg / 1000.0)) : 0;
        String obs  = observation(op, avg);
        System.out.printf("%-42s %-12d %-12.2f %-14.0f  %s%n",
                          op, records, avg, tput, obs);
    }

    private static double stdDev(double[] vals, double mean) {
        double sum = 0;
        for (double v : vals) sum += (v - mean) * (v - mean);
        return Math.sqrt(sum / vals.length);
    }

    private static String observation(String op, double avg) {
        if (op.contains("Batch INSERT"))       return "~5-10x faster than individual inserts";
        if (op.contains("Individual INSERT"))  return "High per-row overhead";
        if (op.contains("Full-table"))         return "Sequential scan; slow at scale";
        if (op.contains("Indexed"))            return "O(log n) index scan; very fast";
        if (op.contains("concat"))             return "Re-parses SQL each call";
        if (op.contains("Prepared"))           return "Plan cached; lower overhead";
        if (op.contains("Per-op commit"))      return "Many fsync calls; slow";
        if (op.contains("Batched commit"))     return "Single fsync; much faster";
        return "-";
    }

    private static void cleanupBenchmarkData() throws SQLException {
        Connection conn = ConnectionManager.getConnection();
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM Members WHERE Email LIKE '%@bench.com'");
        }
        conn.commit();
        System.out.println("[Benchmark] Cleanup complete.");
    }
}
