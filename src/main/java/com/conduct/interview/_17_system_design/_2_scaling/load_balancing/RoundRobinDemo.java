package com.conduct.interview._17_system_design._2_scaling.load_balancing;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Round robin: servers take requests in turn. Good when all requests cost about the same.
 */
public class RoundRobinDemo {

    private static final List<String> servers = List.of("A", "B", "C");
    private static final AtomicInteger counter = new AtomicInteger();

    public static void main(String[] args) {
        for (int i = 1; i <= 6; i++) {
            System.out.println("Request " + i + " -> server " + nextServer()); // A B C A B C
        }
    }

    private static String nextServer() {
        int index = Math.floorMod(counter.getAndIncrement(), servers.size());
        return servers.get(index);
    }
}
