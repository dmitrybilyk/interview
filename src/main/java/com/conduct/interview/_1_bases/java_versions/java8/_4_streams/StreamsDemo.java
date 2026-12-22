package com.conduct.interview._1_bases.java_versions.java8._4_streams;

import java.util.Arrays;
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class StreamsDemo {

    public static void main(String[] args) {
        List<String> names = Arrays.asList("Anna", "Bob", "Christopher", "Dan", "Eve", "Anna");

        // --- filter + map + collect
        List<String> longUpper = names.stream()
                .filter(n -> n.length() > 3)
                .map(String::toUpperCase)
                .collect(Collectors.toList());
        System.out.println("filter+map: " + longUpper);       // [ANNA, CHRISTOPHER, ANNA]

        // --- distinct, sorted, limit, skip
        System.out.println(names.stream().distinct().sorted().collect(Collectors.toList()));
        // [Anna, Bob, Christopher, Dan, Eve]
        System.out.println(names.stream().sorted(Comparator.comparing(String::length).reversed())
                .limit(2).collect(Collectors.toList()));       // [Christopher, Anna]
        System.out.println(names.stream().skip(4).collect(Collectors.toList())); // [Eve, Anna]

        // --- flatMap: list of lists -> one stream
        List<List<Integer>> nested = Arrays.asList(Arrays.asList(1, 2), Arrays.asList(3), Arrays.asList(4, 5));
        System.out.println("map:     " + nested.stream().map(List::size).collect(Collectors.toList()));        // [2, 1, 2]
        System.out.println("flatMap: " + nested.stream().flatMap(List::stream).collect(Collectors.toList()));  // [1, 2, 3, 4, 5]

        // flatMap on words -> letters
        List<String> letters = Stream.of("hi", "yo")
                .flatMap(w -> Arrays.stream(w.split("")))
                .collect(Collectors.toList());
        System.out.println("letters: " + letters);              // [h, i, y, o]

        // --- laziness: nothing runs without a terminal operation
        Stream<String> lazy = names.stream().peek(n -> System.out.println("never printed " + n));
        System.out.println("no terminal op -> peek didn't run");

        // --- order of execution: one element goes through the whole chain
        System.out.println("execution order:");
        Stream.of("a", "bb", "ccc")
                .filter(s -> { System.out.println("  filter " + s); return s.length() > 1; })
                .map(s -> { System.out.println("  map    " + s); return s.toUpperCase(); })
                .findFirst() // short-circuit: "ccc" is never processed
                .ifPresent(s -> System.out.println("  result " + s));

        // --- matching and finding
        System.out.println(names.stream().anyMatch(n -> n.startsWith("C")));  // true
        System.out.println(names.stream().allMatch(n -> n.length() >= 3));    // true
        System.out.println(names.stream().noneMatch(String::isEmpty));        // true
        Optional<String> firstB = names.stream().filter(n -> n.startsWith("B")).findFirst();
        System.out.println(firstB.orElse("none"));                            // Bob

        // --- count, min, max
        System.out.println(names.stream().count());                           // 6
        System.out.println(names.stream().max(Comparator.comparing(String::length)).get()); // Christopher

        // --- primitive streams: no boxing, extra math methods
        System.out.println(IntStream.rangeClosed(1, 5).sum());                // 15
        System.out.println(names.stream().mapToInt(String::length).average().getAsDouble()); // 4.666...
        IntSummaryStatistics stats = names.stream().mapToInt(String::length).summaryStatistics();
        System.out.println(stats); // count=6, sum=28, min=3, average=4.67, max=11

        // --- infinite stream + limit
        System.out.println(Stream.iterate(1, x -> x * 2).limit(8).collect(Collectors.toList()));
        // [1, 2, 4, 8, 16, 32, 64, 128]

        // --- a stream can be used only once
        Stream<String> once = names.stream();
        once.count();
        try {
            once.count();
        } catch (IllegalStateException e) {
            System.out.println("second use: " + e.getMessage());
        }
    }
}
