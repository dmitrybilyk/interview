package com.conduct.interview._17_system_design._3_caching.strategies;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Read-through: the app asks ONLY the cache. The cache was given a loader at setup
 * and calls it itself on a miss.
 * Compare with CacheAsideDemo: getUser() here has no miss handling and no DB call.
 *
 * LoadingCache below is a tiny hand-made version of what Caffeine's LoadingCache does.
 */
public class ReadThroughDemo {

    private static final Map<Integer, String> db = new HashMap<>(Map.of(1, "Anna"));

    // setup, once: tell the cache HOW to load a value by key
    private static final LoadingCache<Integer, String> users = new LoadingCache<>(id -> {
        System.out.print("MISS -> loader reads DB  ");
        return db.get(id);
    });

    public static void main(String[] args) {
        System.out.println(getUser(1)); // MISS -> loader reads DB
        System.out.println(getUser(1)); // HIT

        updateUser(1, "Anna Smith");
        System.out.println(getUser(1)); // MISS -> loader reads DB, fresh value
    }

    // app code: just ask the cache
    private static String getUser(int id) {
        return users.get(id);
    }

    private static void updateUser(int id, String name) {
        db.put(id, name);
        users.invalidate(id); // the next get() reloads it through the loader
    }

    /** Minimal loading cache: a map plus a loader function. */
    static class LoadingCache<K, V> {
        private final Map<K, V> store = new ConcurrentHashMap<>();
        private final Function<K, V> loader;

        LoadingCache(Function<K, V> loader) {
            this.loader = loader;
        }

        V get(K key) {
            // computeIfAbsent runs the loader only on a miss, and only once per key
            // even when many threads miss at the same time (stampede protection)
            return store.computeIfAbsent(key, loader);
        }

        void invalidate(K key) {
            store.remove(key);
        }
    }
}
