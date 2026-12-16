package com.conduct.interview._1_bases.multithreading.types_of_work.io_work;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * How it works inside: many virtual threads share a few real (carrier) threads.
 * While a virtual thread waits, its carrier is free to run another one.
 */
public class CarrierThreadsDemo {

    public static void main(String[] args) {
        Set<String> carriers = ConcurrentHashMap.newKeySet();

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 10_000; i++) {
                executor.submit(() -> {
                    // toString() looks like: VirtualThread[#21]/runnable@ForkJoinPool-1-worker-1
                    carriers.add(Thread.currentThread().toString().split("@")[1]);
                    Thread.sleep(1000); // the carrier is released here
                    return null;
                });
            }
        }

        System.out.println("CPU cores:       " + Runtime.getRuntime().availableProcessors());
        System.out.println("Virtual threads: 10000");
        System.out.println("Carrier threads: " + carriers.size()); // about the number of cores
    }
}
