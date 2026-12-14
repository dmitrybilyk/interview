package com.conduct.interview._1_bases.multithreading.java_concurrent_package.executor_service.future._5_many_futures;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletionService;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Problem: if you loop over Futures in SUBMIT order and call get(), a slow first task
 * makes you wait, even though the other results are ready.
 *
 * ExecutorCompletionService hands Futures back in COMPLETION order:
 * take() blocks until the NEXT task finishes, whichever one it is.
 */
public class CompletionServiceDemo {

    private static long start;

    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newFixedThreadPool(3)) {

            System.out.println("--- plain Futures, read in submit order ---");
            start = System.currentTimeMillis();
            List<Future<String>> futures = new ArrayList<>();
            futures.add(executor.submit(task("slow", 1500)));
            futures.add(executor.submit(task("medium", 700)));
            futures.add(executor.submit(task("fast", 200)));
            for (Future<String> future : futures) {
                String result = future.get();
                System.out.println(elapsed() + " got " + result); // all three arrive at ~1500ms
            }

            System.out.println("\n--- CompletionService, read in completion order ---");
            start = System.currentTimeMillis();
            CompletionService<String> completionService = new ExecutorCompletionService<>(executor);
            completionService.submit(task("slow", 1500));
            completionService.submit(task("medium", 700));
            completionService.submit(task("fast", 200));
            for (int i = 0; i < 3; i++) {
                Future<String> next = completionService.take(); // the next one to FINISH
                String result = next.get(); // already done, does not block
                System.out.println(elapsed() + " got " + result); // fast ~200, medium ~700, slow ~1500
            }
        }
    }

    private static Callable<String> task(String name, long ms) {
        return () -> {
            Thread.sleep(ms);
            return name;
        };
    }

    private static String elapsed() {
        return String.format("[%5d ms]", System.currentTimeMillis() - start);
    }
}
