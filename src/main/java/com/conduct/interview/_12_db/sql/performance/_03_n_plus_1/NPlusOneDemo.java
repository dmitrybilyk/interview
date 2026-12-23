package com.conduct.interview._12_db.sql.performance._03_n_plus_1;

import java.sql.Array;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * N+1: load 500 orders, then their items.
 *   1. N+1 without an index on order_items.order_id   (each of the 500 queries scans 6M rows)
 *   2. N+1 with the index                             (500 fast queries, but 500 round trips)
 *   3. 1 + 1: all items in one query with = ANY(?)    (what Hibernate batch fetching does)
 *   4. one JOIN                                       (what a JPA "join fetch" does)
 *
 * Needs the lab DB: docker compose up -d (in the performance folder). Run main().
 * Simulates network latency to a DB in another host/zone (LATENCY_MS) with a sleep per round trip.
 */
public class NPlusOneDemo {

    static final String URL = "jdbc:postgresql://localhost:5433/shop";
    static final int ORDERS = 500;
    static final int LATENCY_MS = 1; // 0 = same machine; 1-2 ms is typical inside a cloud region

    public static void main(String[] args) throws SQLException {
        try (Connection con = DriverManager.getConnection(URL, "perf", "perf")) {
            try (Statement st = con.createStatement()) {
                st.execute("DROP INDEX IF EXISTS idx_items_order_id");
            }

            System.out.println("1. N+1, no index on order_items.order_id (only 20 orders, 500 would take minutes)");
            measure(() -> nPlusOne(con, 20));

            try (Statement st = con.createStatement()) {
                st.execute("CREATE INDEX idx_items_order_id ON order_items (order_id)");
                st.execute("ANALYZE order_items");
            }

            System.out.println("2. N+1 with the index, " + ORDERS + " orders");
            measure(() -> nPlusOne(con, ORDERS));

            System.out.println("3. 1 + 1 queries: items WHERE order_id = ANY(?)");
            measure(() -> onePlusOne(con, ORDERS));

            System.out.println("4. one JOIN");
            measure(() -> join(con, ORDERS));
            // the index stays: later lessons use it
        }
    }

    // 1 query for the orders + 1 query PER order: what lazy loading does in a loop
    static int nPlusOne(Connection con, int limit) throws SQLException {
        List<Long> orderIds = loadOrderIds(con, limit);
        int items = 0;
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT id, product_id, quantity, price FROM order_items WHERE order_id = ?")) {
            for (Long orderId : orderIds) {          // for (Order o : orders) o.getItems().size();
                ps.setLong(1, orderId);
                items += count(ps);
            }
        }
        return items;
    }

    // 1 query for the orders + 1 query for ALL their items
    static int onePlusOne(Connection con, int limit) throws SQLException {
        List<Long> orderIds = loadOrderIds(con, limit);
        Map<Long, List<Long>> itemsByOrder = new HashMap<>();
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT id, order_id FROM order_items WHERE order_id = ANY(?)")) {
            Array ids = con.createArrayOf("bigint", orderIds.toArray());
            ps.setArray(1, ids);
            roundTrip();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    itemsByOrder.computeIfAbsent(rs.getLong("order_id"), k -> new ArrayList<>()).add(rs.getLong("id"));
                }
            }
        }
        return itemsByOrder.values().stream().mapToInt(List::size).sum();
    }

    // everything in one query
    static int join(Connection con, int limit) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("""
                SELECT o.id, o.total, i.id AS item_id, i.quantity
                FROM (SELECT id, total FROM orders
                      ORDER BY id DESC LIMIT ?) o
                JOIN order_items i ON i.order_id = o.id
                """)) {
            ps.setInt(1, limit);
            return count(ps);
        }
    }

    static List<Long> loadOrderIds(Connection con, int limit) throws SQLException {
        List<Long> ids = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT id FROM orders ORDER BY id DESC LIMIT ?")) {
            ps.setInt(1, limit);
            roundTrip();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getLong(1));
            }
        }
        return ids;
    }

    static int count(PreparedStatement ps) throws SQLException {
        roundTrip();
        int n = 0;
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) n++;
        }
        return n;
    }

    static int queries;

    static void roundTrip() {
        queries++;
        if (LATENCY_MS > 0) {
            try {
                Thread.sleep(LATENCY_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    interface Work { int run() throws SQLException; }

    static void measure(Work work) throws SQLException {
        queries = 0;
        long start = System.nanoTime();
        int rows = work.run();
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.printf("   %,d item rows, %,d queries, %,d ms%n%n", rows, queries, ms);
    }
}
