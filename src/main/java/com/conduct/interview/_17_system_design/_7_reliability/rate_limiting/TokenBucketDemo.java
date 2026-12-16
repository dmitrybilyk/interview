package com.conduct.interview._17_system_design._7_reliability.rate_limiting;

/**
 * Token bucket: each request takes a token, and tokens are added back at a constant speed.
 * A short burst is fine (up to the bucket size), but the average speed is limited.
 */
public class TokenBucketDemo {

    private static final double CAPACITY = 3;
    private static final double TOKENS_PER_SECOND = 2;

    private static double tokens = CAPACITY;
    private static long lastRefill = System.nanoTime();

    public static void main(String[] args) throws InterruptedException {
        send(5);            // burst: 3 OK, 2 rejected
        Thread.sleep(1100); // about 2 new tokens
        System.out.println("--- 1.1 s later");
        send(3);            // 2 OK, 1 rejected
    }

    private static void send(int requests) {
        for (int i = 1; i <= requests; i++) {
            System.out.println("Request " + i + ": " + (allow() ? "200 OK" : "429 Too Many Requests"));
        }
    }

    private static synchronized boolean allow() {
        long now = System.nanoTime();
        double seconds = (now - lastRefill) / 1_000_000_000.0;
        tokens = Math.min(CAPACITY, tokens + seconds * TOKENS_PER_SECOND);
        lastRefill = now;

        if (tokens < 1) {
            return false;
        }
        tokens--;
        return true;
    }
}
