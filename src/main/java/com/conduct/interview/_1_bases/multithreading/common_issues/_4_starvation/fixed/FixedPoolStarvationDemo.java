package com.conduct.interview._1_bases.multithreading.common_issues._4_starvation.fixed;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Same tasks, but slow and quick ones have SEPARATE pools.
 * Slow tasks can't take the quick pool's thread, so the quick task runs at once.
 */
public class FixedPoolStarvationDemo {

    public static void main(String[] args) {
        long start = System.currentTimeMillis();

        try (ExecutorService slowPool = Executors.newFixedThreadPool(2);
             ExecutorService quickPool = Executors.newFixedThreadPool(1)) { // the fix
            for (int i = 1; i <= 4; i++) {
                int id = i;
                slowPool.submit(() -> slowTask(id));
            }

            quickPool.submit(() -> System.out.println(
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
