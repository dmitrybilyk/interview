package com.conduct.interview._17_system_design._4_database.replication;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Writes go to the primary and are copied to the replica a bit later (replication lag).
 * Reading from the replica right after a write can return the OLD value.
 */
public class StaleReadDemo {

    private static final Map<String, String> primary = new ConcurrentHashMap<>(Map.of("name", "Anna"));
    private static final Map<String, String> replica = new ConcurrentHashMap<>(Map.of("name", "Anna"));

    public static void main(String[] args) throws InterruptedException {
        write("name", "Anna Smith");

        System.out.println("Replica, right away: " + replica.get("name")); // Anna - stale
        System.out.println("Primary, right away: " + primary.get("name")); // Anna Smith - the fix for "my own data"

        Thread.sleep(700);
        System.out.println("Replica, later:      " + replica.get("name")); // Anna Smith
    }

    private static void write(String key, String value) {
        primary.put(key, value);
        // the copy arrives 500 ms later
        CompletableFuture.runAsync(() -> replica.put(key, value),
                CompletableFuture.delayedExecutor(500, TimeUnit.MILLISECONDS));
    }
}
