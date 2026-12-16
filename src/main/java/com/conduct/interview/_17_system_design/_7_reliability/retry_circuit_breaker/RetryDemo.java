package com.conduct.interview._17_system_design._7_reliability.retry_circuit_breaker;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Retry with exponential backoff and jitter: wait longer after each failure (200, 400, 800 ms...)
 * plus a random part, so that many clients don't retry at the same moment.
 */
public class RetryDemo {

    private static final int MAX_ATTEMPTS = 4;
    private static int calls = 0;

    public static void main(String[] args) throws InterruptedException {
        long delay = 200;

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                System.out.println("Attempt " + attempt + ": " + callService());
                return;
            } catch (RuntimeException e) {
                System.out.println("Attempt " + attempt + ": " + e.getMessage());
                if (attempt == MAX_ATTEMPTS) {
                    throw e; // give up
                }
                long jitter = ThreadLocalRandom.current().nextLong(100);
                Thread.sleep(delay + jitter);
                delay *= 2;
            }
        }
    }

    private static String callService() {
        calls++;
        if (calls < 3) { // the first two calls fail
            throw new RuntimeException("503 Service Unavailable");
        }
        return "200 OK";
    }
}
