package com.conduct.interview._17_system_design._3_caching.eviction;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * LRU (Least Recently Used): when the cache is full, remove the value nobody used for the longest time.
 */
public class LruCacheDemo {

    static class LruCache<K, V> extends LinkedHashMap<K, V> {
        private final int maxSize;

        LruCache(int maxSize) {
            super(16, 0.75f, true); // true = order by last access
            this.maxSize = maxSize;
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            return size() > maxSize;
        }
    }

    public static void main(String[] args) {
        LruCache<String, Integer> cache = new LruCache<>(2);
        cache.put("A", 1);
        cache.put("B", 2);
        cache.get("A");    // A was just used, so B is now the oldest
        cache.put("C", 3); // no space: B is removed

        System.out.println(cache.keySet()); // [A, C]
    }
}
