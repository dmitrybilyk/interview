package com.conduct.interview._17_system_design._3_caching.strategies;

import java.util.HashMap;
import java.util.Map;

/**
 * Write-through: every write goes to the DB and to the cache.
 * The next read is already a HIT, but each write does two steps.
 */
public class WriteThroughDemo {

    private static final Map<Integer, String> db = new HashMap<>();
    private static final Map<Integer, String> cache = new HashMap<>();

    public static void main(String[] args) {
        saveUser(1, "Anna");
        System.out.println("Cache: " + cache.get(1)); // Anna, no DB read needed

        saveUser(1, "Anna Smith");
        System.out.println("Cache: " + cache.get(1)); // Anna Smith
    }

    private static void saveUser(int id, String name) {
        db.put(id, name);
        cache.put(id, name);
    }
}
