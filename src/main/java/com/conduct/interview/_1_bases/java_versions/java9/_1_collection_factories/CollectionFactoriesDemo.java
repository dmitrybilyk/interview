package com.conduct.interview._1_bases.java_versions.java9._1_collection_factories;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CollectionFactoriesDemo {

    public static void main(String[] args) {
        List<String> list = List.of("a", "b", "c");
        Set<Integer> set = Set.of(1, 2, 3);
        Map<String, Integer> map = Map.of("one", 1, "two", 2);
        Map<String, Integer> big = Map.ofEntries(Map.entry("x", 10), Map.entry("y", 20));
        System.out.println(list + " " + set + " " + map + " " + big);

        try { list.add("d"); } catch (UnsupportedOperationException e) { System.out.println("List.of: immutable"); }
        try { List.of("a", null); } catch (NullPointerException e) { System.out.println("List.of: no nulls"); }
        try { Set.of(1, 1); } catch (IllegalArgumentException e) { System.out.println("Set.of: no duplicates"); }
        try { list.contains(null); } catch (NullPointerException e) { System.out.println("even contains(null) throws"); }

        // Arrays.asList: fixed size, but set() works and writes through to the array
        String[] array = {"x", "y"};
        List<String> asList = Arrays.asList(array);
        asList.set(0, "changed");
        System.out.println("Arrays.asList set -> array[0] = " + array[0]); // changed

        // unmodifiableList is a VIEW: it changes when the source changes
        List<String> source = new ArrayList<>(List.of("a"));
        List<String> view = Collections.unmodifiableList(source);
        List<String> copy = List.copyOf(source);
        source.add("b");
        System.out.println("view=" + view + " copy=" + copy); // view=[a, b] copy=[a]
    }
}
