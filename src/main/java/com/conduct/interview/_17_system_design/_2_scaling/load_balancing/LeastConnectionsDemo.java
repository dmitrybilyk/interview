package com.conduct.interview._17_system_design._2_scaling.load_balancing;

import java.util.Map;
import java.util.TreeMap;

/**
 * Least connections: the request goes to the server with the fewest active requests.
 * Good when some requests are much slower than others.
 */
public class LeastConnectionsDemo {

    // server -> active requests. A is busy with slow requests
    private static final Map<String, Integer> active = new TreeMap<>(Map.of("A", 5, "B", 1, "C", 2));

    public static void main(String[] args) {
        for (int i = 1; i <= 4; i++) {
            String server = leastBusy();
            active.merge(server, 1, Integer::sum);
            System.out.println("Request " + i + " -> server " + server + "   " + active); // never A
        }
    }

    private static String leastBusy() {
        return active.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .orElseThrow()
                .getKey();
    }
}
