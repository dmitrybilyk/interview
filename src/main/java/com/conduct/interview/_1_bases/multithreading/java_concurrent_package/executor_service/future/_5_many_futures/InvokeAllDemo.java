package com.conduct.interview._1_bases.multithreading.java_concurrent_package.executor_service.future._5_many_futures;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * invokeAll(tasks) submits a list of tasks and BLOCKS until ALL of them are finished.
 *  - returns the Futures in the SAME ORDER as the tasks
 *  - every Future is done, so get() won't block
 *  - one task failing does not stop the others; each Future holds its own result or exception
 *
 * invokeAll(tasks, timeout) waits at most that long; tasks still unfinished are cancelled.
 */
public class InvokeAllDemo {

    public static void main(String[] args) throws InterruptedException {
        try (ExecutorService executor = Executors.newFixedThreadPool(3)) {

            System.out.println("--- invokeAll, one task fails ---");
            List<Future<String>> futures = executor.invokeAll(List.of(
                    task("A", 300),
                    failingTask("B", 100),
                    task("C", 600)));
            printAll(futures);

            System.out.println("\n--- invokeAll with a 400ms timeout ---");
            futures = executor.invokeAll(List.of(
                    task("fast", 100),
                    task("slow", 2000)), 400, TimeUnit.MILLISECONDS);
            printAll(futures);
        }
    }

    private static void printAll(List<Future<String>> futures) throws InterruptedException {
        for (Future<String> future : futures) {
            try {
                System.out.println("OK:        " + future.get());
            } catch (ExecutionException e) {
                System.out.println("FAILED:    " + e.getCause().getMessage());
            } catch (CancellationException e) {
                System.out.println("CANCELLED: did not finish in time");
            }
        }
    }

    private static Callable<String> task(String name, long ms) {
        return () -> {
            Thread.sleep(ms);
            return name + " (" + ms + " ms)";
        };
    }

    private static Callable<String> failingTask(String name, long ms) {
        return () -> {
            Thread.sleep(ms);
            throw new IllegalStateException(name + " broke");
        };
    }
}
