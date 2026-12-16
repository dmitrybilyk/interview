package com.conduct.interview._17_system_design._3_caching.strategies;

import java.util.HashMap;
import java.util.Map;

/**
 * Cache-aside: the app checks the cache first and goes to the DB only on a miss.
 * On update: write to the DB, then DELETE the cached value.
 */
public class CacheAsideDemo {

    private static final Map<Integer, String> db = new HashMap<>(Map.of(1, "Anna"));
    private static final Map<Integer, String> cache = new HashMap<>();

    public static void main(String[] args) {
        System.out.println(getUser(1)); // MISS -> DB
        System.out.println(getUser(1)); // HIT

        updateUser(1, "Anna Smith");
        System.out.println(getUser(1)); // MISS -> DB, fresh value
    }

    private static String getUser(int id) {
        String cached = cache.get(id);
        if (cached != null) {
            System.out.print("HIT  ");
            return cached;
        }
        System.out.print("MISS ");
        String user = db.get(id);
        cache.put(id, user);
        return user;
    }

    private static void updateUser(int id, String name) {
        db.put(id, name);
        cache.remove(id); // without this line the old name stays in the cache
    }
}
