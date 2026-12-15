package com.conduct.interview._1_bases.multithreading.common_issues._3_livelock.not_fixed;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Anna and Bob are both hungry, but there is only one spoon.
 * Both are too polite: "you are hungry too, so you eat first".
 * The spoon goes back and forth forever: both threads are active, but nobody eats.
 *
 * Never ends - stop it manually.
 */
public class LivelockDemo {

    private static final Set<String> hungry = ConcurrentHashMap.newKeySet();
    private static volatile String spoonOwner = "Anna";

    public static void main(String[] args) {
        hungry.add("Anna");
        hungry.add("Bob");

        new Thread(() -> eat("Anna", "Bob")).start();
        new Thread(() -> eat("Bob", "Anna")).start();
    }

    private static void eat(String me, String partner) {
        while (hungry.contains(me)) {
            if (!spoonOwner.equals(me)) {
                sleep(100); // not my turn, check again a bit later
                continue;
            }

            if (hungry.contains(partner)) { // the problem: ALWAYS gives the spoon away
                System.out.println(me + ": you eat first, " + partner);
                sleep(500);
                spoonOwner = partner;
                continue;
            }

            System.out.println(me + ": I ate!"); // never reached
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
