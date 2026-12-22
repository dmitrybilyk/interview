package com.conduct.interview._1_bases.java_versions.java21._4_sequenced_collections;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.SequencedMap;

public class SequencedCollectionsDemo {

    public static void main(String[] args) {
        List<String> list = new ArrayList<>(List.of("a", "b", "c"));
        System.out.println(list.getFirst() + " " + list.getLast());   // a c
        list.addFirst("start");
        list.addLast("end");
        System.out.println(list);                                     // [start, a, b, c, end]

        List<String> reversed = list.reversed();                      // a view
        System.out.println(reversed);                                 // [end, c, b, a, start]
        list.removeLast();
        System.out.println("view after removeLast: " + reversed);    // [c, b, a, start]

        LinkedHashSet<Integer> set = new LinkedHashSet<>(List.of(3, 1, 2));
        System.out.println(set.getFirst() + " " + set.getLast());     // 3 2 (no iteration needed)

        SequencedMap<String, Integer> map = new LinkedHashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.putFirst("zero", 0);
        System.out.println(map);                                      // {zero=0, one=1, two=2}
        System.out.println(map.firstEntry() + " " + map.lastEntry()); // zero=0 two=2
        System.out.println(map.reversed());                           // {two=2, one=1, zero=0}
        System.out.println(map.pollFirstEntry() + " -> " + map);      // zero=0 -> {one=1, two=2}
    }
}
