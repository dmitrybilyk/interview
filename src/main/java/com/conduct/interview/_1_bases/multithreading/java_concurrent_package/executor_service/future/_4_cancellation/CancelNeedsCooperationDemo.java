package com.conduct.interview._1_bases.multithreading.java_concurrent_package.executor_service.future._4_cancellation;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * cancel(true) does NOT kill a thread. It only sets the thread's interrupt flag.
 * The task stops only if it reacts to that flag:
 *  - blocking calls like sleep(), wait(), BlockingQueue.take() throw InterruptedException
 *  - a CPU loop must check Thread.currentThread().isInterrupted() itself
 *
 * A task that ignores the flag keeps running to the end, even though its Future
 * already says "cancelled" (and its result is thrown away).
 */
public class CancelNeedsCooperationDemo {

    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {

            // Ignores interruption: busy loop for 1.5s, never checks the flag.
            Future<Long> ignoring = executor.submit(() -> {
                long end = System.currentTimeMillis() + 1500;
                long count = 0;
                while (System.currentTimeMillis() < end) {
                    count++;
                }
                System.out.println("ignoring task:    still finished its work (count=" + count + ")");
                return count;
            });

            // Cooperates: checks the interrupt flag on every iteration.
            Future<Long> cooperative = executor.submit(() -> {
                long count = 0;
                while (!Thread.currentThread().isInterrupted()) {
                    count++;
                }
                System.out.println("cooperative task: saw the interrupt, stopped (count=" + count + ")");
                return count;
            });

            Thread.sleep(300);
            System.out.println("main: cancelling both tasks");
            ignoring.cancel(true);
            cooperative.cancel(true);

            // Both Futures report "cancelled" right away...
            System.out.println("ignoring.isCancelled    = " + ignoring.isCancelled());
            System.out.println("cooperative.isCancelled = " + cooperative.isCancelled());
            // ...but the ignoring task keeps using a thread for ~1 more second.
        }
    }
}
