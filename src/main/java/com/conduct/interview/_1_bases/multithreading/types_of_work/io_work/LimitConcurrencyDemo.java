package com.conduct.interview._1_bases.multithreading.types_of_work.io_work;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

/**
 * Virtual threads have no pool size, so nothing protects the DB from 1000 calls at once.
 * Don't pool virtual threads - limit access to the resource with a Semaphore.
 */
public class LimitConcurrencyDemo {

    private static final Semaphore dbLimit = new Semaphore(10); // max 10 DB calls at a time

    public static void main(String[] args) {
        long start = System.currentTimeMillis();

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 50; i++) {
                executor.submit(() -> {
                    dbLimit.acquire();
                    try {
                        Thread.sleep(500); // DB call
                    } finally {
                        dbLimit.release();
                    }
                    return null;
                });
            }
        }

        // 50 calls, 10 at a time, 500 ms each -> ~2500 ms
        System.out.println("Took: " + (System.currentTimeMillis() - start) + " ms");
    }
}
