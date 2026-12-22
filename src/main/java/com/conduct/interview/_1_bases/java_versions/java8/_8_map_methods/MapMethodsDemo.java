package com.conduct.interview._1_bases.java_versions.java8._8_map_methods;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class MapMethodsDemo {

    public static void main(String[] args) throws InterruptedException {
        // TreeMap only to print keys in a stable order
        Map<String, Integer> stock = new TreeMap<>();
        stock.put("apple", 5);

        // --- getOrDefault
        System.out.println("getOrDefault: " + stock.getOrDefault("pear", 0));           // 0

        // --- putIfAbsent: returns the OLD value
        System.out.println("putIfAbsent apple -> " + stock.putIfAbsent("apple", 100));  // 5 (not replaced)
        System.out.println("putIfAbsent pear  -> " + stock.putIfAbsent("pear", 3));     // null (added)
        System.out.println(stock);                                                     // {apple=5, pear=3}

        // --- computeIfAbsent: lazy creation, returns the CURRENT value
        Map<String, List<String>> byLetter = new TreeMap<>();
        for (String w : Arrays.asList("apple", "avocado", "banana", "blueberry", "cherry")) {
            byLetter.computeIfAbsent(w.substring(0, 1), k -> new ArrayList<>()).add(w);
        }
        System.out.println("computeIfAbsent: " + byLetter); // {a=[apple, avocado], b=[banana, blueberry], c=[cherry]}

        // putIfAbsent creates the value every time, computeIfAbsent only when needed
        Map<String, String> cache = new HashMap<>();
        cache.put("k", "cached");
        cache.putIfAbsent("k", expensive("putIfAbsent"));              // expensive() IS called
        cache.computeIfAbsent("k", k -> expensive("computeIfAbsent")); // NOT called

        // --- computeIfPresent: only for existing keys; null result removes the key
        stock.computeIfPresent("apple", (k, v) -> v + 10);
        stock.computeIfPresent("kiwi", (k, v) -> v + 10);   // kiwi missing -> nothing happens
        System.out.println("computeIfPresent: " + stock);   // {apple=15, pear=3}
        stock.computeIfPresent("pear", (k, v) -> v - 3 == 0 ? null : v - 3); // reaches 0 -> removed
        System.out.println("pear sold out:    " + stock);   // {apple=15}

        // --- compute: always runs, old value may be null
        stock.compute("apple", (k, v) -> v == null ? 1 : v + 1);
        stock.compute("plum", (k, v) -> v == null ? 1 : v + 1);
        System.out.println("compute:          " + stock);   // {apple=16, plum=1}

        // --- merge: the best tool for counting / summing / joining
        String text = "to be or not to be";
        Map<String, Integer> counts = new TreeMap<>();
        for (String w : text.split(" ")) {
            counts.merge(w, 1, Integer::sum); // missing -> put 1, present -> old + 1
        }
        System.out.println("merge count:      " + counts);  // {be=2, not=1, or=1, to=2}

        Map<String, String> tags = new TreeMap<>();
        tags.merge("java", "lambda", (old, v) -> old + "," + v);
        tags.merge("java", "stream", (old, v) -> old + "," + v);
        System.out.println("merge join:       " + tags);    // {java=lambda,stream}

        // merge returning null removes the key: decrement and drop at zero
        counts.merge("not", -1, (old, v) -> old + v == 0 ? null : old + v);
        System.out.println("merge to zero:    " + counts);  // {be=2, or=1, to=2}

        // --- forEach, replaceAll, removeIf
        counts.forEach((k, v) -> System.out.print(k + ":" + v + " "));
        System.out.println();
        counts.replaceAll((k, v) -> v * 10);
        System.out.println("replaceAll:       " + counts);  // {be=20, or=10, to=20}
        counts.entrySet().removeIf(e -> e.getValue() < 20);
        System.out.println("removeIf:         " + counts);  // {be=20, to=20}

        // --- thread-safe counting: merge on ConcurrentHashMap is atomic
        Map<String, Integer> plain = new HashMap<>();
        Map<String, Integer> concurrent = new ConcurrentHashMap<>();
        ExecutorService pool = Executors.newFixedThreadPool(8);
        for (int i = 0; i < 10_000; i++) {
            pool.submit(() -> {
                synchronized (plain) { // without this, get+put on HashMap loses updates
                    plain.put("hits", plain.getOrDefault("hits", 0) + 1);
                }
                concurrent.merge("hits", 1, Integer::sum); // atomic, no lock needed
            });
        }
        pool.shutdown();
        pool.awaitTermination(10, TimeUnit.SECONDS);
        System.out.println("HashMap+lock=" + plain.get("hits") + " ConcurrentHashMap.merge=" + concurrent.get("hits"));

        // --- pitfall: changing the same map inside computeIfAbsent
        try {
            Map<Integer, Long> memo = new HashMap<>();
            System.out.println(fib(30, memo));
        } catch (java.util.ConcurrentModificationException e) {
            System.out.println("recursive computeIfAbsent -> ConcurrentModificationException");
        }
    }

    static String expensive(String caller) {
        System.out.println("  expensive() called by " + caller);
        return "new";
    }

    // looks clever, but changes the map from inside its own computeIfAbsent
    static long fib(int n, Map<Integer, Long> memo) {
        if (n < 2) return n;
        return memo.computeIfAbsent(n, k -> fib(k - 1, memo) + fib(k - 2, memo));
    }
}
