package com.conduct.interview._17_system_design._7_reliability.rate_limiting;

/**
 * Fixed window: max N requests per time window, then the counter starts from 0 again.
 */
public class FixedWindowDemo {

    private static final int LIMIT = 3;
    private static final long WINDOW_MS = 1000;

    private static long windowStart = System.currentTimeMillis();
    private static int count = 0;

    public static void main(String[] args) throws InterruptedException {
        for (int i = 1; i <= 5; i++) {
            System.out.println("Request " + i + ": " + (allow() ? "200 OK" : "429 Too Many Requests"));
        }

        Thread.sleep(1100); // a new window starts
        System.out.println("Request 6: " + (allow() ? "200 OK" : "429 Too Many Requests"));
    }

    private static synchronized boolean allow() {
        long now = System.currentTimeMillis();
        if (now - windowStart >= WINDOW_MS) {
            windowStart = now;
            count = 0;
        }
        if (count >= LIMIT) {
            return false;
        }
        count++;
        return true;
    }
}
