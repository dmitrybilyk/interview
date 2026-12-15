package com.conduct.interview._1_bases.multithreading.java_concurrent_package.executor_service.completable_future._2_combining;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * thenCombine(): two INDEPENDENT async calls run in parallel, then their results are merged.
 * 1s + 1s of work takes ~1s in total.
 */
public class ThenCombineDemo {

    public static void main(String[] args) {
        long start = System.currentTimeMillis();

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            CompletableFuture<Integer> price = CompletableFuture.supplyAsync(() -> load(100), executor);
            CompletableFuture<Integer> delivery = CompletableFuture.supplyAsync(() -> load(15), executor);

            int total = price.thenCombine(delivery, (p, d) -> p + d).join();
            System.out.println("Total: " + total); // 115
        }

        System.out.println("Took: " + (System.currentTimeMillis() - start) + " ms"); // ~1000
    }

    private static int load(int value) {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return value;
    }
}
