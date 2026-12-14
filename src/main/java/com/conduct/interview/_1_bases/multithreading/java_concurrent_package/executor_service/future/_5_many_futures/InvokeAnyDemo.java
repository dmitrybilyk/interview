package com.conduct.interview._1_bases.multithreading.java_concurrent_package.executor_service.future._5_many_futures;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * invokeAny(tasks) returns the result of the FIRST task that SUCCEEDS
 * (not a Future - the value itself) and cancels all the others.
 *  - failed tasks are skipped, as long as some other task succeeds
 *  - if ALL tasks fail, it throws ExecutionException
 *
 * Typical use: ask several mirrors/replicas the same question, take the fastest answer.
 */
public class InvokeAnyDemo {

    public static void main(String[] args) throws InterruptedException {
        try (ExecutorService executor = Executors.newFixedThreadPool(3)) {

            System.out.println("--- fastest successful task wins ---");
            try {
                String winner = executor.invokeAny(List.of(
                        failingTask("mirror-1", 100), // fastest, but fails -> ignored
                        task("mirror-2", 500),        // first to SUCCEED -> wins
                        task("mirror-3", 2000)));     // slow -> cancelled
                System.out.println("winner: " + winner);
            } catch (ExecutionException e) {
                System.out.println("unexpected: " + e.getCause());
            }

            System.out.println("\n--- all tasks fail ---");
            try {
                executor.invokeAny(List.of(
                        failingTask("mirror-1", 100),
                        failingTask("mirror-2", 200)));
            } catch (ExecutionException e) {
                System.out.println("ExecutionException, cause: " + e.getCause().getMessage());
            }
        }
    }

    private static Callable<String> task(String name, long ms) {
        return () -> {
            try {
                Thread.sleep(ms);
                return name;
            } catch (InterruptedException e) {
                System.out.println(name + ": cancelled, another task already won");
                throw e;
            }
        };
    }

    private static Callable<String> failingTask(String name, long ms) {
        return () -> {
            Thread.sleep(ms);
            throw new IllegalStateException(name + " is down");
        };
    }
}
