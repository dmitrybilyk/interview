package com.conduct.interview._1_bases.multithreading.java_concurrent_package.executor_service.completable_future._3_many_futures;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * anyOf(): completes as soon as the FIRST future completes.
 * Typical use: ask several servers for the same data, take the fastest answer.
 */
public class AnyOfDemo {

    public static void main(String[] args) {
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            CompletableFuture<String> slow = CompletableFuture.supplyAsync(() -> call("slow server", 2000), executor);
            CompletableFuture<String> fast = CompletableFuture.supplyAsync(() -> call("fast server", 300), executor);

            Object first = CompletableFuture.anyOf(slow, fast).join(); // Object, because the types may differ
            System.out.println("First answer: " + first); // fast server
        } // close() still waits for the slow task: anyOf() does not cancel it
    }

    private static String call(String server, long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return server;
    }
}
