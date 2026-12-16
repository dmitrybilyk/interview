package com.conduct.interview._1_bases.multithreading.types_of_work.io_work;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 1000 "HTTP calls", 1 second each.
 *  - 100 platform threads : 100 calls at a time -> ~10 s
 *  - virtual threads      : all calls wait at the same time -> ~1 s
 */
public class PlatformVsVirtualDemo {

    public static void main(String[] args) {
        run("100 platform threads", Executors.newFixedThreadPool(100));
        run("Virtual threads", Executors.newVirtualThreadPerTaskExecutor());
    }

    private static void run(String name, ExecutorService executor) {
        long start = System.currentTimeMillis();

        try (executor) {
            for (int i = 0; i < 1000; i++) {
                executor.submit(PlatformVsVirtualDemo::httpCall);
            }
        } // close() waits for all tasks

        System.out.println(name + ": " + (System.currentTimeMillis() - start) + " ms");
    }

    private static void httpCall() {
        try {
            Thread.sleep(1000); // only waiting, no CPU used
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
