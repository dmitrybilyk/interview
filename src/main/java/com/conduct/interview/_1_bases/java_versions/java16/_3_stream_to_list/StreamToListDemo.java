package com.conduct.interview._1_bases.java_versions.java16._3_stream_to_list;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class StreamToListDemo {

    public static void main(String[] args) {
        List<String> source = Arrays.asList("b", null, "a");

        List<String> collected = source.stream().collect(Collectors.toList());
        collected.add("c");                                     // fine: mutable
        System.out.println("collect(toList()): " + collected);  // [b, null, a, c]

        List<String> toList = source.stream().toList();
        System.out.println("toList(): " + toList);              // [b, null, a]: nulls allowed
        try {
            toList.add("c");
        } catch (UnsupportedOperationException e) {
            System.out.println("toList() is unmodifiable");
        }

        try {
            source.stream().collect(Collectors.toUnmodifiableList());
        } catch (NullPointerException e) {
            System.out.println("toUnmodifiableList() rejects nulls");
        }
    }
}
