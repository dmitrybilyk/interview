package com.conduct.interview._1_bases.multithreading.java_concurrent_package.executor_service.future._3_exceptions;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The big gotcha: submit() + never calling get() = the exception disappears silently.
 *
 *  - execute(task) : an exception goes to the thread's UncaughtExceptionHandler,
 *                    which by default prints a stack trace. At least you SEE it.
 *  - submit(task)  : the exception is stored in the Future. If nobody calls get(),
 *                    nobody ever finds out - no log, no crash, nothing.
 *
 * Fix: always call get() on the Future (or catch and log inside the task itself).
 */
public class SwallowedExceptionDemo {

    public static void main(String[] args) throws InterruptedException {
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {

            System.out.println("1) execute() with a failing task:");
            executor.execute(() -> {
                throw new RuntimeException("Boom from execute()");
            });
            Thread.sleep(300); // a stack trace appears on stderr

            System.out.println("\n2) submit() with a failing task, Future ignored:");
            executor.submit(() -> {
                throw new RuntimeException("Boom from submit()");
            });
            Thread.sleep(300);
            System.out.println("...no stack trace. The exception was silently lost.");

            System.out.println("\n3) Safe version: log the error inside the task itself:");
            executor.submit(() -> {
                try {
                    throw new RuntimeException("Boom, but handled");
                } catch (RuntimeException e) {
                    System.out.println("Task logged its own error: " + e.getMessage());
                }
            });
        }
    }
}
