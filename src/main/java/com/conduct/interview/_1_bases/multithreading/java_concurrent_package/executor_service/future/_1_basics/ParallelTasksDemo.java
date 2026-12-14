package com.conduct.interview._1_bases.multithreading.java_concurrent_package.executor_service.future._1_basics;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Why Future is useful: start several slow tasks first, collect results later.
 * 3 tasks * 2 seconds each take ~2 seconds in total (not 6), because they run in parallel.
 *
 * Common mistake: calling get() right after each submit() - that makes it sequential again
 * (see SequentialByMistakeDemo).
 */
public class ParallelTasksDemo {

    public static void main(String[] args) throws Exception {
        long start = System.currentTimeMillis();

        try (ExecutorService executor = Executors.newFixedThreadPool(3)) {

            // Step 1: start ALL tasks. Nothing blocks here.
            List<Future<Integer>> futures = new ArrayList<>();
            for (int i = 1; i <= 3; i++) {
                int taskId = i;
                futures.add(executor.submit(() -> {
                    System.out.println("Task " + taskId + " started on " + Thread.currentThread().getName());
                    Thread.sleep(2000);
                    return taskId * 10;
                }));
            }

            // Step 2: collect results. The first get() waits ~2s,
            // the others return almost immediately - they finished at the same time.
            for (Future<Integer> future : futures) {
                System.out.println("Result: " + future.get());
            }
        }

        System.out.println("Total time: " + (System.currentTimeMillis() - start) + " ms (~2000, not 6000)");
    }
}
