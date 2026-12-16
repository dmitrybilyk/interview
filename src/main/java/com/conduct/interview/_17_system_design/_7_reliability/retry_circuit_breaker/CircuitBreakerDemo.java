package com.conduct.interview._17_system_design._7_reliability.retry_circuit_breaker;

/**
 * Circuit breaker: after several failures in a row, stop calling the broken service for a while.
 *  CLOSED    - calls go through
 *  OPEN      - fail at once, no call is made
 *  HALF_OPEN - the pause is over, one test call decides: CLOSED or OPEN again
 */
public class CircuitBreakerDemo {

    enum State { CLOSED, OPEN, HALF_OPEN }

    private static final int MAX_FAILURES = 3;
    private static final long PAUSE_MS = 1000;

    private static State state = State.CLOSED;
    private static int failures = 0;
    private static long openedAt;
    private static boolean serviceIsUp = false;

    public static void main(String[] args) throws InterruptedException {
        for (int i = 1; i <= 5; i++) {
            System.out.println("Call " + i + ": " + call() + " -> " + state); // after 3 failures: OPEN
        }

        serviceIsUp = true; // the service was repaired
        Thread.sleep(1100);
        System.out.println("Call 6: " + call() + " -> " + state); // the test call works: CLOSED
    }

    private static String call() {
        if (state == State.OPEN) {
            if (System.currentTimeMillis() - openedAt < PAUSE_MS) {
                return "fallback, service not called";
            }
            state = State.HALF_OPEN;
        }

        if (serviceIsUp) {
            state = State.CLOSED;
            failures = 0;
            return "200 OK";
        }

        failures++;
        if (state == State.HALF_OPEN || failures >= MAX_FAILURES) {
            state = State.OPEN;
            openedAt = System.currentTimeMillis();
        }
        return "503 error";
    }
}
