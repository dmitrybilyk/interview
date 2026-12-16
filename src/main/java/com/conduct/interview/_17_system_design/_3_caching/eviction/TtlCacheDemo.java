package com.conduct.interview._17_system_design._3_caching.eviction;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * TTL (time to live): a cached value expires after some time.
 * The data can be old, but never older than the TTL.
 */
public class TtlCacheDemo {

    record Entry(String value, long expiresAt) {}

    private static final long TTL_MS = 500;
    private static final Map<String, Entry> cache = new ConcurrentHashMap<>();

    public static void main(String[] args) throws InterruptedException {
        put("price", "100");
        System.out.println("Right away:   " + get("price")); // 100

        Thread.sleep(600);
        System.out.println("After 600 ms: " + get("price")); // null -> load from the DB again
    }

    private static void put(String key, String value) {
        cache.put(key, new Entry(value, System.currentTimeMillis() + TTL_MS));
    }

    private static String get(String key) {
        Entry entry = cache.get(key);
        if (entry == null || System.currentTimeMillis() > entry.expiresAt()) {
            cache.remove(key);
            return null;
        }
        return entry.value();
    }
}
