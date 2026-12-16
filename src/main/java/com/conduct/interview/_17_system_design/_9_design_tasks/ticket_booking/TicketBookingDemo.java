package com.conduct.interview._17_system_design._9_design_tasks.ticket_booking;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 100 users want the same seat at the same moment. Only one may get it.
 * "Check that it's free" and "book it" must be ONE atomic step.
 */
public class TicketBookingDemo {

    private static final Map<String, String> bookings = new ConcurrentHashMap<>(); // seat -> user

    public static void main(String[] args) {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 1; i <= 100; i++) {
                String user = "user-" + i;
                executor.submit(() -> {
                    if (book("A1", user)) {
                        System.out.println(user + " got the seat"); // printed only once
                    }
                });
            }
        }
        System.out.println("Seat A1 belongs to " + bookings.get("A1"));
    }

    private static boolean book(String seat, String user) {
        // atomic. In a DB: UPDATE seats SET user_id = ? WHERE id = ? AND user_id IS NULL
        return bookings.putIfAbsent(seat, user) == null;
    }
}
