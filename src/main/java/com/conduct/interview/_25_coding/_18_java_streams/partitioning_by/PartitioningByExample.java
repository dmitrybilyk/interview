package com.conduct.interview._25_coding._18_java_streams.partitioning_by;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

// partitioningBy — поділ рівно на дві групи за умовою
// Відмінність від groupingBy: ключі завжди true і false, ОБИДВА присутні, навіть якщо група порожня
public class PartitioningByExample {

    static Map<Boolean, List<Integer>> evenAndOdd(int from, int to) {
        return IntStream.rangeClosed(from, to)
                .boxed()
                .collect(Collectors.partitioningBy(n -> n % 2 == 0));
    }

    public static void main(String[] args) {
        System.out.println(evenAndOdd(1, 6)); // {false=[1, 3, 5], true=[2, 4, 6]}
        System.out.println(evenAndOdd(1, 1)); // {false=[1], true=[]}
    }
}
