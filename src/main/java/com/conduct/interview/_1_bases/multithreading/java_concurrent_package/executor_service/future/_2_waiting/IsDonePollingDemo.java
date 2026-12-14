package com.conduct.interview._1_bases.multithreading.java_concurrent_package.executor_service.future._2_waiting;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * isDone() never blocks, so you can check on a task while doing other work.
 * Once isDone() is true, get() returns immediately.
 *
 * Note: isDone() is true for ANY kind of finish - success, failure or cancellation.
 * Polling in a loop is also wasteful; it is fine for a demo or a progress bar,
 * but usually get(timeout) or CompletableFuture callbacks are better.
 */
public class IsDonePollingDemo {

    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {

            Future<Integer> future = executor.submit(() -> {
                Thread.sleep(1000);
                return 99;
            });

            while (!future.isDone()) {
                System.out.println("Not ready yet, doing something else...");
                Thread.sleep(250);
            }

            // We know it's done, so this get() does not block.
            System.out.println("Ready: " + future.get());
        }
    }
}
