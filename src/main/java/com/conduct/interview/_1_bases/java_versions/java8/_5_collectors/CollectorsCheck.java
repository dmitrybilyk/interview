package com.conduct.interview._1_bases.java_versions.java8._5_collectors;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CollectorsCheck {
    public static void main(String[] args) {
        List<String> list = Stream.of("one", "two", "three")
                .collect(Collectors.toList());
        list.add("four");
        list.forEach(System.out::println);
    }
}
