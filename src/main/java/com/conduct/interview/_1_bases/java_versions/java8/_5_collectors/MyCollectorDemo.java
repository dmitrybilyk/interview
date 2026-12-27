package com.conduct.interview._1_bases.java_versions.java8._5_collectors;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Stream;

/** Our own toList(), to see what a collector is made of. */
public class MyCollectorDemo {

    // Collector.of(supplier, accumulator, combiner)
    static <T> Collector<T, ?, List<T>> myToList() {
        return Collector.of(
                () -> {                                     // 1. supplier: give me an empty bag
                    System.out.println("new bag");
                    return new ArrayList<T>();
                },
                (bag, item) -> {                            // 2. accumulator: put one item into the bag
                    System.out.println("add " + item);
                    bag.add(item);
                },
                (left, right) -> {                          // 3. combiner: pour the right bag into the left one
                    System.out.println("merge " + left + " + " + right);
                    left.addAll(right);
                    return left;
                });
    }

    // What collect(myToList()) does for a sequential stream, written by hand
    static List<String> byHand() {
        List<String> bag = new ArrayList<>();
        for (String item : new String[]{"one", "two", "three"}) {
            bag.add(item);
        }
        return bag;
    }

    public static void main(String[] args) {
        System.out.println("--- sequential: one bag, no merge");
        System.out.println(Stream.of("one", "two", "three").collect(myToList()));

        System.out.println("--- by hand: same result");
        System.out.println(byHand());

        // Order of the "new bag" / "add" lines can change on every run, the final list is always the same
        System.out.println("--- parallel: several bags, then merge");
        System.out.println(Stream.of("one", "two", "three").parallel().collect(myToList()));
    }
}
