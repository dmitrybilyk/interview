package com.conduct.interview._17_system_design._7_reliability.idempotency;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The client pays, but the answer is lost, so it sends the same request again.
 *  - without a key : the user pays twice
 *  - with a key    : the second request gets the saved result of the first one
 */
public class IdempotentPaymentDemo {

    private static int balance = 100;
    private static final Map<String, String> processed = new ConcurrentHashMap<>(); // in real life: a DB table

    public static void main(String[] args) {
        charge(30);
        charge(30); // retry
        System.out.println("Without a key: balance = " + balance); // 40 - charged twice

        balance = 100;
        payOnce("payment-123", 30);
        payOnce("payment-123", 30); // retry with the SAME key
        System.out.println("With a key:    balance = " + balance); // 70 - charged once
    }

    private static String payOnce(String idempotencyKey, int amount) {
        return processed.computeIfAbsent(idempotencyKey, key -> charge(amount));
    }

    private static String charge(int amount) {
        balance -= amount;
        return "PAID " + amount;
    }
}
