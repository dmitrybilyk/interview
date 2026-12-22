package com.conduct.interview._1_bases.java_versions.java10._2_unmodifiable_copies;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class UnmodifiableCopiesDemo {

    public static void main(String[] args) {
        List<String> source = new ArrayList<>(List.of("a", "b"));
        List<String> copy = List.copyOf(source);
        source.add("c");
        System.out.println("source=" + source + " copy=" + copy); // copy=[a, b]

        List<String> immutable = List.of("x");
        System.out.println("copyOf(List.of) is same object: " + (List.copyOf(immutable) == immutable)); // true

        List<Integer> squares = List.of(1, 2, 3).stream().map(x -> x * x)
                .collect(Collectors.toUnmodifiableList());
        try {
            squares.add(16);
        } catch (UnsupportedOperationException e) {
            System.out.println("toUnmodifiableList -> can't add");
        }

        System.out.println(Optional.of("value").orElseThrow()); // value
        try {
            Optional.empty().orElseThrow();
        } catch (java.util.NoSuchElementException e) {
            System.out.println("orElseThrow on empty -> " + e.getMessage());
        }
    }
}
