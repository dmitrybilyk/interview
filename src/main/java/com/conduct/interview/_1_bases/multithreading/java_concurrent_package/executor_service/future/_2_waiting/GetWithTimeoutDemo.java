package com.conduct.interview._1_bases.multithreading.java_concurrent_package.executor_service.future._2_waiting;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Plain get() can wait forever if the task hangs. get(timeout, unit) waits at most that long,
 * then throws TimeoutException.
 *
 * Important: the timeout only stops the WAITING. The task itself keeps running in the pool.
 * If you no longer need the result, cancel the task yourself.
 */
public class GetWithTimeoutDemo {

    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {

            // Fast task: finishes before the timeout, so get() just returns the result.
            Future<String> fast = executor.submit(() -> {
                Thread.sleep(200);
                return "fast result";
            });
            System.out.println("Fast: " + fast.get(1, TimeUnit.SECONDS));

            // Slow task: takes 3s, but we are only willing to wait 1s.
            Future<String> slow = executor.submit(() -> {
                Thread.sleep(3000);
                return "slow result";
            });

            try {
                slow.get(1, TimeUnit.SECONDS);
            } catch (TimeoutException e) {
                System.out.println("Slow: gave up waiting after 1s");

                // The task is NOT stopped by the timeout - it is still running.
                System.out.println("Slow: isDone = " + slow.isDone()); // false

                // We don't need it anymore, so free the thread.
                slow.cancel(true);
                System.out.println("Slow: cancelled = " + slow.isCancelled()); // true
            }
        }
    }
}
