package com.conduct.interview._1_bases.java_versions.java11._4_small_additions;

import static java.util.function.Predicate.not;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;

public class SmallAdditionsDemo {

    public static void main(String[] args) {
        List<String> words = List.of("java", " ", "", "stream");

        System.out.println(words.stream().filter(not(String::isBlank)).collect(Collectors.toList())); // [java, stream]

        BinaryOperator<Integer> sum = (var a, var b) -> a + b;
        System.out.println(sum.apply(2, 3));                    // 5

        String[] array = words.toArray(String[]::new);
        System.out.println(Arrays.toString(array));             // [java,  , , stream]

        System.out.println(Optional.empty().isEmpty());         // true
    }
}
