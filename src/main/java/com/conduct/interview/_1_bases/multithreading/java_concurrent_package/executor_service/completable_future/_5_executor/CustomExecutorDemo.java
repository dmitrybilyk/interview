package com.conduct.interview._1_bases.multithreading.java_concurrent_package.executor_service.completable_future._5_executor;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Where does the task run?
 *  - supplyAsync(task)           : shared ForkJoinPool.commonPool()
 *  - supplyAsync(task, executor) : your own pool - preferred for blocking work (DB, HTTP)
 */
public class CustomExecutorDemo {

    public static void main(String[] args) {
        CompletableFuture.runAsync(() -> print("default")).join(); // ForkJoinPool.commonPool-worker-1

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            CompletableFuture.runAsync(() -> print("custom"), executor).join(); // pool-1-thread-1
        }
    }

    private static void print(String label) {
        System.out.println(label + " -> " + Thread.currentThread().getName());
    }
}
