package com.conduct.interview._1_bases.multithreading.common_issues._3_livelock.fixed;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Same as LivelockDemo, but politeness has a limit:
 * after giving the spoon away 3 times, you stop giving way and eat.
 */
public class FixedLivelockDemo {

    private static final int MAX_POLITE = 3;

    private static final Set<String> hungry = ConcurrentHashMap.newKeySet();
    private static volatile String spoonOwner = "Anna";

    public static void main(String[] args) {
        hungry.add("Anna");
        hungry.add("Bob");

        new Thread(() -> eat("Anna", "Bob")).start();
        new Thread(() -> eat("Bob", "Anna")).start();
    }

    private static void eat(String me, String partner) {
        int timesGivenAway = 0;

        while (hungry.contains(me)) {
            if (!spoonOwner.equals(me)) {
                sleep(100); // not my turn, check again a bit later
                continue;
            }

            if (hungry.contains(partner) && timesGivenAway < MAX_POLITE) { // the fix: a limit
                timesGivenAway++;
                System.out.println(me + ": you eat first, " + partner);
                sleep(500);
                spoonOwner = partner;
                continue;
            }

            System.out.println(me + ": I ate!");
            hungry.remove(me);
            spoonOwner = partner;
        }
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
