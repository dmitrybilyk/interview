package com.conduct.interview._1_bases.multithreading.java_concurrent_package.executor_service.completable_future._2_combining;

import java.util.concurrent.CompletableFuture;

/**
 * thenCompose(): the second async call NEEDS the result of the first one.
 * Like flatMap: with thenApply() you would get a nested CompletableFuture<CompletableFuture<String>>.
 */
public class ThenComposeDemo {

    public static void main(String[] args) {
        String order = findUserId("Anna")
                .thenCompose(userId -> findLastOrder(userId)) // starts only after the user id is known
                .join();

        System.out.println(order); // Last order of user 42
    }

    private static CompletableFuture<Integer> findUserId(String name) {
        return CompletableFuture.supplyAsync(() -> 42);
    }

    private static CompletableFuture<String> findLastOrder(int userId) {
        return CompletableFuture.supplyAsync(() -> "Last order of user " + userId);
    }
}
