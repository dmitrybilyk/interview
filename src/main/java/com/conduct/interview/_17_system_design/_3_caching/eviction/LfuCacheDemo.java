package com.conduct.interview._17_system_design._3_caching.eviction;

import java.util.HashMap;
import java.util.Map;

/**
 * LFU (Least Frequently Used): when the cache is full, remove the value that was used the FEWEST times.
 * In this example LRU would remove A (used longest ago), but LFU keeps it because it was used most.
 */
public class LfuCacheDemo {

    static class LfuCache<K, V> {
        private final int maxSize;
        private final Map<K, V> values = new HashMap<>();
        private final Map<K, Integer> counts = new HashMap<>(); // key -> how many times it was used

        LfuCache(int maxSize) {
            this.maxSize = maxSize;
        }

        V get(K key) {
            if (!values.containsKey(key)) {
                return null;
            }
            counts.merge(key, 1, Integer::sum);
            return values.get(key);
        }

        void put(K key, V value) {
            if (!values.containsKey(key) && values.size() == maxSize) {
                K leastUsed = counts.entrySet().stream()
                        .min(Map.Entry.comparingByValue())
                        .orElseThrow()
                        .getKey();
                values.remove(leastUsed);
                counts.remove(leastUsed);
                System.out.println("Removed " + leastUsed + " (used the fewest times)");
            }
            values.put(key, value);
            counts.merge(key, 1, Integer::sum);
        }

        @Override
        public String toString() {
            return "values=" + values.keySet() + ", uses=" + counts;
        }
    }

    public static void main(String[] args) {
        LfuCache<String, Integer> cache = new LfuCache<>(2);
        cache.put("A", 1);
        cache.get("A");
        cache.get("A");    // A is popular: used 3 times
        cache.put("B", 2); // B: used 1 time, but B is the most RECENT
        cache.put("C", 3); // no space: LRU would remove A, LFU removes B

        System.out.println(cache); // A and C stay
    }
}
