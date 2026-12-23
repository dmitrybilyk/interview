package com.conduct.interview._12_db.sql.performance._08_batch_writes;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Insert 20 000 rows from Java in different ways:
 *   1. one INSERT per row, autocommit ON   (a commit = a WAL flush to disk, per row)
 *   2. one INSERT per row, ONE transaction
 *   3. JDBC batch: addBatch() / executeBatch()
 *   4. JDBC batch + reWriteBatchedInserts=true  (the driver rewrites it into multi-row INSERT ... VALUES (..), (..))
 * COPY (the fastest) is in 01_copy_vs_insert.sql.
 *
 * Needs the lab DB: docker compose up -d (in the performance folder). Run main().
 */
public class BatchInsertDemo {

    static final String URL = "jdbc:postgresql://localhost:5433/shop";
    static final int ROWS = 20_000;
    static final String INSERT = "INSERT INTO batch_test (id, name, amount) VALUES (?, ?, ?)";

    public static void main(String[] args) throws SQLException {
        try (Connection con = DriverManager.getConnection(URL, "perf", "perf")) {
            try (Statement st = con.createStatement()) {
                st.execute("DROP TABLE IF EXISTS batch_test");
                st.execute("CREATE TABLE batch_test (id bigint PRIMARY KEY, name text, amount numeric(10,2))");
            }

            // only 1/10 of the rows here: a commit per row is so slow that 20 000 rows take over a minute
            measure(con, "1. row by row, autocommit (a commit per row)", ROWS / 10, () -> {
                con.setAutoCommit(true);
                try (PreparedStatement ps = con.prepareStatement(INSERT)) {
                    for (int i = 0; i < ROWS / 10; i++) {
                        bind(ps, i);
                        ps.executeUpdate();
                    }
                }
            });

            measure(con, "2. row by row, one transaction", ROWS, () -> {
                con.setAutoCommit(false);
                try (PreparedStatement ps = con.prepareStatement(INSERT)) {
                    for (int i = 0; i < ROWS; i++) {
                        bind(ps, i);
                        ps.executeUpdate();
                    }
                }
                con.commit();
            });

            measure(con, "3. JDBC batch of 1000, one transaction", ROWS, () -> {
                con.setAutoCommit(false);
                batchInsert(con);
                con.commit();
            });
        }

        // reWriteBatchedInserts is a connection property of the Postgres driver
        try (Connection con = DriverManager.getConnection(URL + "?reWriteBatchedInserts=true", "perf", "perf")) {
            measure(con, "4. JDBC batch + reWriteBatchedInserts=true", ROWS, () -> {
                con.setAutoCommit(false);
                batchInsert(con);
                con.commit();
            });
            try (Statement st = con.createStatement()) {
                st.execute("DROP TABLE batch_test");
            }
            con.commit();
        }
    }

    static void batchInsert(Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(INSERT)) {
            for (int i = 0; i < ROWS; i++) {
                bind(ps, i);
                ps.addBatch();
                if ((i + 1) % 1000 == 0) {
                    ps.executeBatch(); // send 1000 rows at once
                }
            }
            ps.executeBatch();
        }
    }

    static void bind(PreparedStatement ps, int i) throws SQLException {
        ps.setLong(1, i);
        ps.setString(2, "name " + i);
        ps.setBigDecimal(3, java.math.BigDecimal.valueOf(i % 1000, 2));
    }

    interface Work { void run() throws SQLException; }

    static void measure(Connection con, String name, int rows, Work work) throws SQLException {
        try (Statement st = con.createStatement()) {
            st.execute("TRUNCATE batch_test");
        }
        if (!con.getAutoCommit()) con.commit();
        long start = System.nanoTime();
        work.run();
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.printf("%-48s %,7d rows %,7d ms  -> %,8d rows/s%n", name, rows, ms, rows * 1000L / Math.max(ms, 1));
    }
}
