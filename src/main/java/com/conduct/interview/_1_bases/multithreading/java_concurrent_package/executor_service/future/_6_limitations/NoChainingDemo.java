package com.conduct.interview._1_bases.multithreading.java_concurrent_package.executor_service.future._6_limitations;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Future's main limitation: the only way to use the result is get(), which BLOCKS.
 * You can't say "when this is done, do that" - you must wait and then do it yourself.
 * No callbacks, no chaining, no combining two Futures, no way to complete it manually.
 *
 * CompletableFuture fixes this: thenApply / thenAccept / thenCombine run the next step
 * automatically when the previous one finishes, without blocking your thread.
 */
public class NoChainingDemo {

    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {

            System.out.println("--- Future: main thread must block between steps ---");
            Future<Integer> userId = executor.submit(() -> {
                Thread.sleep(500);
                return 42;
            });
            int id = userId.get(); // main is stuck here for ~500ms
            Future<String> userName = executor.submit(() -> "user-" + id);
            System.out.println("main: got " + userName.get()); // and stuck again

            System.out.println("\n--- CompletableFuture: describe the steps, main stays free ---");
            CompletableFuture<Void> pipeline = CompletableFuture
                    .supplyAsync(() -> {
                        sleep(500);
                        return 42;
                    }, executor)
                    .thenApply(uid -> "user-" + uid)                       // runs when the previous step is done
                    .thenAccept(name -> System.out.println("callback: got " + name));

            System.out.println("main: not blocked, doing other work...");
            pipeline.join(); // only so the demo doesn't exit before the callback runs
        }
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
