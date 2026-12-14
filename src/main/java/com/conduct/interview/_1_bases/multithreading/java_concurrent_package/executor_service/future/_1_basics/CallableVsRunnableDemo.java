package com.conduct.interview._1_bases.multithreading.java_concurrent_package.executor_service.future._1_basics;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * submit() accepts both Callable and Runnable, and both give you a Future:
 *
 *  - Callable<T>  : returns a value and MAY throw checked exceptions  -> Future<T>
 *  - Runnable     : returns nothing, can't throw checked exceptions   -> Future<?>, get() returns null
 *  - submit(Runnable, result) : Runnable plus a fixed value for get() to return
 *
 * Even with no value, the Future is still useful: get() waits for the task to finish
 * and tells you if it failed.
 */
public class CallableVsRunnableDemo {

    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {

            // Callable: the lambda returns a value.
            Future<Integer> callableFuture = executor.submit(() -> {
                Thread.sleep(100); // allowed: Callable.call() declares "throws Exception"
                return 42;
            });
            System.out.println("Callable result: " + callableFuture.get()); // 42

            // Runnable: the lambda returns nothing (println is void).
            Future<?> runnableFuture = executor.submit(() -> System.out.println("Runnable is running"));
            System.out.println("Runnable result: " + runnableFuture.get()); // null - but we know it finished

            // Runnable + fixed result: get() returns the value you passed in.
            Future<String> withResult = executor.submit(() -> System.out.println("Runnable with result"), "DONE");
            System.out.println("Runnable-with-result: " + withResult.get()); // DONE
        }
    }
}
