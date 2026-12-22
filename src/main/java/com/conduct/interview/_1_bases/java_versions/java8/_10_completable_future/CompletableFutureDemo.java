package com.conduct.interview._1_bases.java_versions.java8._10_completable_future;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CompletableFutureDemo {

    static String slow(String value, int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return value;
    }

    public static void main(String[] args) {
        ExecutorService io = Executors.newFixedThreadPool(4); // own pool for "I/O" calls

        // thenApply = map
        CompletableFuture<Integer> length = CompletableFuture
                .supplyAsync(() -> slow("hello", 100), io)
                .thenApply(String::length);
        System.out.println("thenApply: " + length.join());                  // 5

        // thenCompose = flatMap: second call needs the first result
        CompletableFuture<String> orders = CompletableFuture
                .supplyAsync(() -> slow("user-42", 100), io)
                .thenCompose(userId -> CompletableFuture.supplyAsync(() -> slow("orders of " + userId, 100), io));
        System.out.println("thenCompose: " + orders.join());                // orders of user-42

        // thenCombine: two independent calls in parallel (~200 ms total, not 400)
        long start = System.currentTimeMillis();
        CompletableFuture<String> price = CompletableFuture.supplyAsync(() -> slow("100 EUR", 200), io);
        CompletableFuture<String> stock = CompletableFuture.supplyAsync(() -> slow("in stock", 200), io);
        String page = price.thenCombine(stock, (p, s) -> p + ", " + s).join();
        System.out.println("thenCombine: " + page + " in ~" + (System.currentTimeMillis() - start) + " ms");

        // allOf: wait for many
        CompletableFuture<String> a = CompletableFuture.supplyAsync(() -> slow("A", 50), io);
        CompletableFuture<String> b = CompletableFuture.supplyAsync(() -> slow("B", 80), io);
        CompletableFuture.allOf(a, b).join();
        System.out.println("allOf: " + a.join() + b.join());               // AB

        // errors: exceptionally gives a fallback
        String safe = CompletableFuture
                .supplyAsync(() -> { if (true) throw new IllegalStateException("service down"); return "ok"; }, io)
                .thenApply(String::toUpperCase)              // skipped because of the error
                .exceptionally(ex -> "fallback (" + ex.getCause().getMessage() + ")")
                .join();
        System.out.println("exceptionally: " + safe);      // fallback (service down)

        // handle: sees both result and error
        String handled = CompletableFuture.supplyAsync(() -> "data", io)
                .handle((res, ex) -> ex == null ? "got " + res : "error")
                .join();
        System.out.println("handle: " + handled);          // got data

        io.shutdown();
    }
}
