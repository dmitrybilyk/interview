package com.conduct.interview._1_bases.multithreading.java_concurrent_package.executor_service.future._4_cancellation;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * cancel() depends on WHEN you call it:
 *  - task still waiting in the queue -> it will never run (cancel(false) is enough)
 *  - task running                    -> cancel(true) interrupts it, cancel(false) lets it finish
 *  - task already finished           -> too late: cancel() returns false and changes nothing
 */
public class CancelBeforeStartDemo {

    public static void main(String[] args) throws Exception {
        // One thread only, so the second task has to wait in the queue.
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {

            Future<?> first = executor.submit(() -> {
                sleep(1000);
                System.out.println("first task: done");
            });

            Future<?> queued = executor.submit(() ->
                    System.out.println("queued task: RAN (this should not be printed)"));

            // queued has not started yet - cancel(false) removes it, no interrupt needed.
            System.out.println("cancel queued task   -> " + queued.cancel(false)); // true

            first.get(); // wait for the first task to finish

            // first is already done - nothing to cancel.
            System.out.println("cancel finished task -> " + first.cancel(true)); // false
            System.out.println("first.isCancelled = " + first.isCancelled());   // false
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
