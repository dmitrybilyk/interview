package com.conduct.interview._1_bases.multithreading.java_concurrent_package.executor_service.future._3_exceptions;

import java.io.IOException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * What happens when a task throws:
 *  1. Nothing visible happens right away - no crash, no stack trace.
 *  2. The exception is stored inside the Future (like a result would be).
 *  3. isDone() is true - it can't tell success from failure.
 *  4. get() re-throws it in the CALLING thread, wrapped in ExecutionException.
 *     The original exception is e.getCause().
 */
public class ExecutionExceptionDemo {

    public static void main(String[] args) throws InterruptedException {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {

            Future<Integer> future = executor.submit(() -> {
                Thread.sleep(200);
                // A Callable may throw checked exceptions too.
                throw new IOException("file not found");
            });

            Thread.sleep(500); // the task has already failed by now

            // (1) Nothing was printed. (3) isDone() says "done", not "failed".
            System.out.println("isDone      = " + future.isDone());      // true
            System.out.println("isCancelled = " + future.isCancelled()); // false

            // (4) The exception comes out only here.
            try {
                future.get();
            } catch (ExecutionException e) {
                System.out.println("get() threw:  " + e.getClass().getSimpleName());
                System.out.println("real cause:   " + e.getCause());
                System.out.println("caught in thread: " + Thread.currentThread().getName()); // main, not the pool thread
            }

            // The stored exception does not go away: every get() throws it again.
            try {
                future.get();
            } catch (ExecutionException e) {
                System.out.println("second get() threw again: " + e.getCause().getMessage());
            }
        }
    }
}
