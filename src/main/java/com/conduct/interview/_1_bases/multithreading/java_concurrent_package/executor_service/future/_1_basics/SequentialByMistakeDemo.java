package com.conduct.interview._1_bases.multithreading.java_concurrent_package.executor_service.future._1_basics;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Common mistake: calling get() right after each submit().
 *
 * get() blocks until that ONE task is finished, so the next submit() only happens after
 * the previous task is already done. The 3 threads in the pool are there, but only one
 * is ever busy - 3 tasks * 2s = ~6s, exactly like a plain loop without any threads.
 *
 * Compare with ParallelTasksDemo: submit ALL tasks first, then call get() -> ~2s.
 */
public class SequentialByMistakeDemo {

    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newFixedThreadPool(3)) {

            System.out.println("--- WRONG: submit + get in the same loop ---");
            long start = System.currentTimeMillis();
            for (int i = 1; i <= 3; i++) {
                Future<Integer> future = executor.submit(slowTask(i));
                int result = future.get(); // main waits HERE, so task i+1 is not even submitted yet
                System.out.println("  result " + result);
            }
            System.out.println("Total: " + (System.currentTimeMillis() - start) + " ms (~6000)");

            // Same mistake, written on one line - easy to miss in code review:
            //   int result = executor.submit(task).get();

            System.out.println("\n--- RIGHT: submit all first, then get ---");
            start = System.currentTimeMillis();
            Future<Integer> f1 = executor.submit(slowTask(1));
            Future<Integer> f2 = executor.submit(slowTask(2));
            Future<Integer> f3 = executor.submit(slowTask(3)); // all 3 are running at the same time now
            System.out.println("  results " + f1.get() + ", " + f2.get() + ", " + f3.get());
            System.out.println("Total: " + (System.currentTimeMillis() - start) + " ms (~2000)");
        }
    }

    private static Callable<Integer> slowTask(int id) {
        return () -> {
            System.out.println("  task " + id + " started on " + Thread.currentThread().getName());
            Thread.sleep(2000);
            return id * 10;
        };
    }
}
