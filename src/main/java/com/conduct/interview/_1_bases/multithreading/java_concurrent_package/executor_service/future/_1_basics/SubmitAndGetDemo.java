package com.conduct.interview._1_bases.multithreading.java_concurrent_package.executor_service.future._1_basics;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * The core idea of Future:
 *  - submit() returns IMMEDIATELY with a Future; the task runs in the background.
 *  - get() BLOCKS the calling thread until the result is ready.
 *  - isDone() checks the status WITHOUT blocking.
 */
public class SubmitAndGetDemo {

    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {

            Future<String> future = executor.submit(() -> {
                Thread.sleep(1000); // pretend this is a slow DB / HTTP call
                return "data from DB";
            });

            // We get here right away - submit() did not wait for the task.
            System.out.println("submit() returned, isDone = " + future.isDone()); // false

            // The main thread is free to do something else meanwhile.
            System.out.println("main: doing other work while the task runs...");

            // Now we need the result - get() blocks until the task finishes (~1s).
            long start = System.currentTimeMillis();
            String result = future.get();
            System.out.println("get() returned '" + result + "' after waiting "
                    + (System.currentTimeMillis() - start) + " ms");

            System.out.println("isDone = " + future.isDone()); // true

            // The result is stored in the Future: calling get() again returns at once
            // and does NOT run the task a second time.
            System.out.println("second get() returns immediately: " + future.get());
        }
    }
}
