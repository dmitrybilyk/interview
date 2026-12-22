package com.conduct.interview._1_bases.java_versions.java9._2_stream_optional_additions;

import static java.util.stream.Collectors.filtering;
import static java.util.stream.Collectors.flatMapping;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toSet;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

public class StreamOptionalAdditionsDemo {

    static class Emp {
        final String dept;
        final int salary;
        final List<String> skills;

        Emp(String dept, int salary, List<String> skills) {
            this.dept = dept;
            this.salary = salary;
            this.skills = skills;
        }

        String getDept() { return dept; }
        int getSalary() { return salary; }
        List<String> getSkills() { return skills; }
    }

    static Optional<String> findUser(int id) {
        return id % 2 == 0 ? Optional.of("user" + id) : Optional.empty();
    }

    public static void main(String[] args) {
        List<Integer> nums = List.of(1, 2, 3, 10, 11, 2);

        // takeWhile stops at the first failure, filter checks everything
        System.out.println("takeWhile <5: " + nums.stream().takeWhile(x -> x < 5).collect(toList())); // [1, 2, 3]
        System.out.println("filter    <5: " + nums.stream().filter(x -> x < 5).collect(toList()));    // [1, 2, 3, 2]
        System.out.println("dropWhile <5: " + nums.stream().dropWhile(x -> x < 5).collect(toList())); // [10, 11, 2]

        // iterate with a condition = for (i = 1; i <= 100; i *= 2)
        System.out.println(Stream.iterate(1, i -> i <= 100, i -> i * 2).collect(toList())); // [1, 2, 4, 8, 16, 32, 64]

        String maybeNull = null;
        System.out.println("ofNullable count: " + Stream.ofNullable(maybeNull).count());    // 0

        // --- Optional additions
        findUser(2).ifPresentOrElse(u -> System.out.println("found " + u), () -> System.out.println("not found"));
        findUser(3).ifPresentOrElse(u -> System.out.println("found " + u), () -> System.out.println("not found"));
        System.out.println("or: " + findUser(3).or(() -> findUser(4)).get());   // user4

        // Optional.stream: keep only the found ones
        List<String> found = Stream.of(1, 2, 3, 4)
                .map(StreamOptionalAdditionsDemo::findUser)
                .flatMap(Optional::stream)
                .collect(toList());
        System.out.println("Optional::stream: " + found);                      // [user2, user4]

        // --- Collectors.filtering keeps empty groups, filter() before groupingBy drops them
        List<Emp> emps = List.of(
                new Emp("IT", 5000, List.of("java", "sql")),
                new Emp("IT", 3000, List.of("java", "k8s")),
                new Emp("HR", 2000, List.of("excel")));

        Map<String, List<Integer>> filterFirst = emps.stream()
                .filter(e -> e.getSalary() > 2500)
                .collect(groupingBy(Emp::getDept, TreeMap::new, mapping(Emp::getSalary, toList())));
        Map<String, List<Integer>> withFiltering = emps.stream()
                .collect(groupingBy(Emp::getDept, TreeMap::new,
                        filtering(e -> e.getSalary() > 2500, mapping(Emp::getSalary, toList()))));
        System.out.println("filter first: " + filterFirst);   // {IT=[5000, 3000]}        HR is gone
        System.out.println("filtering:    " + withFiltering); // {HR=[], IT=[5000, 3000]} HR kept

        // flatMapping: all distinct skills per dept
        Map<String, Set<String>> skills = emps.stream()
                .collect(groupingBy(Emp::getDept, TreeMap::new, flatMapping(e -> e.getSkills().stream(), toSet())));
        System.out.println("flatMapping:  " + skills);        // {HR=[excel], IT=[java, sql, k8s]} (set order may vary)
    }
}
