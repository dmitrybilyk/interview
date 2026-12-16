package com.conduct.interview._1_bases.multithreading.types_of_work.io_work;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Ways to start a virtual thread. The code inside is ordinary blocking code.
 */
public class CreateVirtualThreadDemo {

    public static void main(String[] args) throws InterruptedException {
        // 1. One thread
        Thread thread = Thread.startVirtualThread(() -> print("startVirtualThread"));
        thread.join(); // virtual threads are daemon: without join() main could exit first

        // 2. Builder, when you want a name
        Thread named = Thread.ofVirtual().name("my-virtual").start(() -> print("ofVirtual"));
        named.join();

        // 3. Executor: a NEW virtual thread per task, no pool. The usual choice in real code
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            executor.submit(() -> print("executor"));
        } // close() waits for the tasks
    }

    private static void print(String how) {
        Thread t = Thread.currentThread();
        System.out.println(how + ": name='" + t.getName() + "', virtual=" + t.isVirtual() + ", daemon=" + t.isDaemon());
    }
}
