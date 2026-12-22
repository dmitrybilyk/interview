package com.conduct.interview._1_bases.java_versions.java8._6_grouping;

import static java.util.stream.Collectors.averagingInt;
import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.maxBy;
import static java.util.stream.Collectors.summarizingInt;
import static java.util.stream.Collectors.summingInt;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toSet;

import java.util.Arrays;
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;

public class GroupingDemo {

    static class Employee {
        final String name;
        final String dept;
        final String city;
        final int salary;

        Employee(String name, String dept, String city, int salary) {
            this.name = name;
            this.dept = dept;
            this.city = city;
            this.salary = salary;
        }

        String getName() { return name; }
        String getDept() { return dept; }
        String getCity() { return city; }
        int getSalary() { return salary; }

        @Override
        public String toString() { return name; }
    }

    static final List<Employee> EMPLOYEES = Arrays.asList(
            new Employee("Anna", "IT", "Kyiv", 5000),
            new Employee("Bob", "IT", "Lviv", 4000),
            new Employee("Carl", "HR", "Kyiv", 3000),
            new Employee("Dina", "HR", "Lviv", 3500),
            new Employee("Eve", "Sales", "Kyiv", 2500),
            new Employee("Fred", "IT", "Kyiv", 6000));

    public static void main(String[] args) {
        // TreeMap::new everywhere below only to make the printed order stable

        // 1. simplest form: Map<dept, List<Employee>>
        Map<String, List<Employee>> byDept = EMPLOYEES.stream()
                .collect(groupingBy(Employee::getDept, TreeMap::new, toList()));
        System.out.println("byDept:      " + byDept);      // {HR=[Carl, Dina], IT=[Anna, Bob, Fred], Sales=[Eve]}

        // 2. COUNT(*)
        Map<String, Long> countByDept = EMPLOYEES.stream()
                .collect(groupingBy(Employee::getDept, TreeMap::new, counting()));
        System.out.println("count:       " + countByDept); // {HR=2, IT=3, Sales=1}

        // 3. SUM and AVG
        Map<String, Integer> sumByDept = EMPLOYEES.stream()
                .collect(groupingBy(Employee::getDept, TreeMap::new, summingInt(Employee::getSalary)));
        Map<String, Double> avgByDept = EMPLOYEES.stream()
                .collect(groupingBy(Employee::getDept, TreeMap::new, averagingInt(Employee::getSalary)));
        System.out.println("sum:         " + sumByDept);   // {HR=6500, IT=15000, Sales=2500}
        System.out.println("avg:         " + avgByDept);   // {HR=3250.0, IT=5000.0, Sales=2500.0}

        // 4. mapping: keep only names (List) / distinct cities (Set) / names as a String
        Map<String, List<String>> namesByDept = EMPLOYEES.stream()
                .collect(groupingBy(Employee::getDept, TreeMap::new, mapping(Employee::getName, toList())));
        Map<String, Set<String>> citiesByDept = EMPLOYEES.stream()
                .collect(groupingBy(Employee::getDept, TreeMap::new, mapping(Employee::getCity, toSet())));
        Map<String, String> namesText = EMPLOYEES.stream()
                .collect(groupingBy(Employee::getDept, TreeMap::new, mapping(Employee::getName, joining(", "))));
        System.out.println("names:       " + namesByDept);  // {HR=[Carl, Dina], IT=[Anna, Bob, Fred], Sales=[Eve]}
        System.out.println("cities:      " + citiesByDept); // {HR=[Lviv, Kyiv], IT=[Lviv, Kyiv], Sales=[Kyiv]} (HashSet: order may vary)
        System.out.println("joined:      " + namesText);    // {HR=Carl, Dina, IT=Anna, Bob, Fred, Sales=Eve}

        // 5. MAX per group: maxBy returns Optional, collectingAndThen unwraps it
        Map<String, Optional<Employee>> topOptional = EMPLOYEES.stream()
                .collect(groupingBy(Employee::getDept, TreeMap::new,
                        maxBy(Comparator.comparingInt(Employee::getSalary))));
        Map<String, Employee> topByDept = EMPLOYEES.stream()
                .collect(groupingBy(Employee::getDept, TreeMap::new,
                        collectingAndThen(maxBy(Comparator.comparingInt(Employee::getSalary)), Optional::get)));
        System.out.println("max (opt):   " + topOptional);  // {HR=Optional[Dina], IT=Optional[Fred], Sales=Optional[Eve]}
        System.out.println("max:         " + topByDept);    // {HR=Dina, IT=Fred, Sales=Eve}

        // 6. all statistics per group in one pass
        Map<String, IntSummaryStatistics> statsByDept = EMPLOYEES.stream()
                .collect(groupingBy(Employee::getDept, TreeMap::new, summarizingInt(Employee::getSalary)));
        System.out.println("IT stats:    " + statsByDept.get("IT")); // count=3, sum=15000, min=4000, avg=5000, max=6000

        // 7. multi-level: GROUP BY dept, city
        Map<String, Map<String, List<String>>> byDeptAndCity = EMPLOYEES.stream()
                .collect(groupingBy(Employee::getDept, TreeMap::new,
                        groupingBy(Employee::getCity, TreeMap::new, mapping(Employee::getName, toList()))));
        System.out.println("dept->city:  " + byDeptAndCity);
        // {HR={Kyiv=[Carl], Lviv=[Dina]}, IT={Kyiv=[Anna, Fred], Lviv=[Bob]}, Sales={Kyiv=[Eve]}}

        // 8. computed key
        Map<String, List<Employee>> byBand = EMPLOYEES.stream()
                .collect(groupingBy(e -> e.getSalary() >= 4000 ? "high" : "low", TreeMap::new, toList()));
        System.out.println("band:        " + byBand);       // {high=[Anna, Bob, Fred], low=[Carl, Dina, Eve]}

        // 9. top-2 earners per dept
        Map<String, List<Employee>> top2 = EMPLOYEES.stream()
                .collect(groupingBy(Employee::getDept, TreeMap::new,
                        collectingAndThen(toList(), list -> list.stream()
                                .sorted(Comparator.comparingInt(Employee::getSalary).reversed())
                                .limit(2)
                                .collect(toList()))));
        System.out.println("top2:        " + top2);         // {HR=[Dina, Carl], IT=[Fred, Anna], Sales=[Eve]}

        // 10. group, then pick the best group: department with the highest total salary
        String richestDept = EMPLOYEES.stream()
                .collect(groupingBy(Employee::getDept, summingInt(Employee::getSalary)))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("none");
        System.out.println("richest dept: " + richestDept); // IT

        // 11. word frequency + top 3
        String text = "the cat and the dog and the bird";
        Map<String, Long> freq = Arrays.stream(text.split(" "))
                .collect(groupingBy(Function.identity(), TreeMap::new, counting()));
        System.out.println("frequency:   " + freq);         // {and=2, bird=1, cat=1, dog=1, the=3}
        List<String> top3 = freq.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(3)
                .map(Map.Entry::getKey)
                .collect(toList());
        System.out.println("top3 words:  " + top3);         // [the, and, bird]

        // 12. group strings by length
        Map<Integer, List<String>> byLength = Arrays.stream(text.split(" ")).distinct()
                .collect(groupingBy(String::length, TreeMap::new, toList()));
        System.out.println("by length:   " + byLength);     // {3=[the, cat, and, dog], 4=[bird]}
    }
}
