package com.conduct.interview._1_bases.multithreading.java_concurrent_package.executor_service.future._4_cancellation;

import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * cancel(true) on a running task:
 *  - interrupts the worker thread (here it wakes the task up from sleep())
 *  - isCancelled() and isDone() both become true
 *  - get() throws CancellationException (unchecked - easy to forget to catch!)
 */
public class CancelRunningTaskDemo {

    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {

            Future<String> future = executor.submit(() -> {
                try {
                    System.out.println("task: started, sleeping 5s");
                    Thread.sleep(5000);
                    return "finished";
                } catch (InterruptedException e) {
                    System.out.println("task: interrupted, stopping early");
                    throw e;
                }
            });

            Thread.sleep(500);

            boolean cancelled = future.cancel(true); // true = interrupt the thread if it's running
            System.out.println("cancel() returned " + cancelled); // true
            System.out.println("isCancelled = " + future.isCancelled()); // true
            System.out.println("isDone      = " + future.isDone());      // true

            try {
                future.get();
            } catch (CancellationException e) {
                System.out.println("get() threw CancellationException");
            }
        }
    }
}
