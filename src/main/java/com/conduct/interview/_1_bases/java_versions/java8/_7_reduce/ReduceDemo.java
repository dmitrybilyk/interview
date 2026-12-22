package com.conduct.interview._1_bases.java_versions.java8._7_reduce;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ReduceDemo {

    static class Order {
        int total;

        Order(int total) { this.total = total; }
    }

    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(1, 2, 3, 4, 5);

        // --- form 1: identity + accumulator
        int sum = nums.stream().reduce(0, Integer::sum);
        int product = nums.stream().reduce(1, (a, b) -> a * b);
        System.out.println("sum=" + sum + " product=" + product);           // sum=15 product=120

        // --- form 2: no identity -> Optional (empty stream has no answer)
        Optional<Integer> max = nums.stream().reduce(Integer::max);
        Optional<Integer> maxOfEmpty = Collections.<Integer>emptyList().stream().reduce(Integer::max);
        System.out.println("max=" + max.get() + " maxOfEmpty=" + maxOfEmpty); // max=5 maxOfEmpty=Optional.empty

        // --- form 3: different result type, needs a combiner
        List<String> words = Arrays.asList("java", "is", "fun");
        int totalLength = words.parallelStream().reduce(0, (acc, w) -> acc + w.length(), Integer::sum);
        System.out.println("total length=" + totalLength);                  // 9

        // --- reduce on objects: pick the "best" one
        String longest = words.stream().reduce((a, b) -> a.length() >= b.length() ? a : b).get();
        System.out.println("longest=" + longest);                           // java

        // --- immutable values: a good fit for reduce
        List<BigDecimal> prices = Arrays.asList(new BigDecimal("9.99"), new BigDecimal("0.01"), new BigDecimal("5"));
        System.out.println("BigDecimal sum=" + prices.stream().reduce(BigDecimal.ZERO, BigDecimal::add)); // 15.00

        // --- rule 1: identity must be neutral
        int bad = IntStream.rangeClosed(1, 5).boxed().parallel().reduce(10, Integer::sum);
        System.out.println("identity=10, sequential would be 25, parallel gives " + bad); // > 25

        // --- rule 2: function must be associative (subtraction is not)
        int seqMinus = nums.stream().reduce(0, (a, b) -> a - b);
        int parMinus = nums.parallelStream().reduce(0, (a, b) -> a - b);
        System.out.println("minus: sequential=" + seqMinus + " parallel=" + parMinus); // -15 vs something else

        // --- rule 3: no mutation. One shared identity object, many threads -> wrong total
        List<Order> orders = IntStream.rangeClosed(1, 1000).mapToObj(i -> new Order(1)).collect(Collectors.toList());
        Order wrong = orders.parallelStream().reduce(new Order(0), (acc, o) -> {
            acc.total += o.total; // mutates the ONE shared identity
            return acc;
        });
        System.out.println("mutating reduce: expected 1000, got " + wrong.total);

        // fix 1: collect creates a new container per thread
        Order right = orders.parallelStream().collect(
                () -> new Order(0),                  // supplier: a new container for each thread
                (acc, o) -> acc.total += o.total,    // accumulator: fill it
                (a, b) -> a.total += b.total);       // combiner: merge two containers
        System.out.println("collect:         expected 1000, got " + right.total);

        // fix 2: the simplest one
        System.out.println("mapToInt.sum:    " + orders.parallelStream().mapToInt(o -> o.total).sum());

        // reduce vs joining for strings
        System.out.println(words.stream().reduce("", (a, b) -> a + b));   // works, but makes a new String each step
        System.out.println(words.stream().collect(Collectors.joining()));  // better
    }
}
