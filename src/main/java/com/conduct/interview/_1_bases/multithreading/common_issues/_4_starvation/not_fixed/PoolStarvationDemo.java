package com.conduct.interview._1_bases.multithreading.common_issues._4_starvation.not_fixed;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 2 pool threads, 4 slow tasks, 1 quick task.
 * The slow tasks take both threads, so the quick task waits ~6 seconds to do almost nothing.
 */
public class PoolStarvationDemo {

    public static void main(String[] args) {
        long start = System.currentTimeMillis();

        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            for (int i = 1; i <= 4; i++) {
                int id = i;
                pool.submit(() -> slowTask(id));
            }

            pool.submit(() -> System.out.println(
                    "QUICK task waited " + (System.currentTimeMillis() - start) + " ms"));
        }
    }

    private static void slowTask(int id) {
        System.out.println("Slow task " + id + " started");
        try {
            Thread.sleep(3000); // e.g. a slow report or HTTP call
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
