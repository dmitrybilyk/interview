package com.conduct.interview._1_bases.java_versions.java8._4_streams;

import java.util.stream.Collectors;
import java.util.stream.Stream;

public class StreamsCheck {
    public static void main(String[] args) {
        Stream.iterate(1, x -> x * 2)
                .limit(8)                    // "I need only 8"
                .collect(Collectors.toList());   // [1, 2, 4, 8, 16, 32, 64, 128]
    }
//    Start with stream of streams
}
