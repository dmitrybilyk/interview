package com.conduct.interview._1_bases.java_versions.java21._1_virtual_threads;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

public class VirtualThreadsDemo {

    static void fakeIo() {
        try {
            Thread.sleep(Duration.ofSeconds(1)); // like waiting for DB / HTTP
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static long run(ExecutorService executor, int tasks) {
        long start = System.currentTimeMillis();
        try (executor) { // close() waits for all tasks (ExecutorService is AutoCloseable since 19)
            IntStream.range(0, tasks).forEach(i -> executor.submit(VirtualThreadsDemo::fakeIo));
        }
        return System.currentTimeMillis() - start;
    }

    public static void main(String[] args) throws InterruptedException {
        Thread vt = Thread.ofVirtual().name("my-virtual").start(() ->
                System.out.println("hello from " + Thread.currentThread()));
        vt.join();
        System.out.println("isVirtual: " + vt.isVirtual());   // true

        int tasks = 10_000;

        // 10k tasks that each wait 1 s, on a pool of 200 platform threads: 10000 / 200 = 50 waves = ~50 s
        // (not run here, too slow). Try a smaller number to compare:
        long platform = run(Executors.newFixedThreadPool(200), 1_000);
        System.out.println("1 000 tasks, 200 platform threads: ~" + platform + " ms");  // ~5000 ms

        // the same blocking code on virtual threads: all 10k wait at the same time
        long virtual = run(Executors.newVirtualThreadPerTaskExecutor(), tasks);
        System.out.println("10 000 tasks, virtual threads:     ~" + virtual + " ms");   // ~1000 ms
    }
}
