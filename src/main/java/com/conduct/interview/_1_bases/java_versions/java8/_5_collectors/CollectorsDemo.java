package com.conduct.interview._1_bases.java_versions.java8._5_collectors;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class CollectorsDemo {

    static class Employee {
        final String name;
        final String dept;
        final int salary;

        Employee(String name, String dept, int salary) {
            this.name = name;
            this.dept = dept;
            this.salary = salary;
        }

        String getName() { return name; }
        String getDept() { return dept; }
        int getSalary() { return salary; }

        @Override
        public String toString() { return name; }
    }

    static final List<Employee> EMPLOYEES = Arrays.asList(
            new Employee("Anna", "IT", 5000),
            new Employee("Bob", "IT", 4000),
            new Employee("Carl", "HR", 3000),
            new Employee("Dina", "HR", 3500),
            new Employee("Eve", "Sales", 2500),
            new Employee("Fred", "IT", 6000));

    public static void main(String[] args) {
        // --- to collections
        List<String> names = EMPLOYEES.stream().map(Employee::getName).collect(Collectors.toList());
        Set<String> depts = EMPLOYEES.stream().map(Employee::getDept).collect(Collectors.toSet());
        TreeSet<String> sortedDepts = EMPLOYEES.stream().map(Employee::getDept)
                .collect(Collectors.toCollection(TreeSet::new));
        List<String> readOnly = EMPLOYEES.stream().map(Employee::getName)
                .collect(Collectors.collectingAndThen(Collectors.toList(), Collections::unmodifiableList));
        System.out.println("toList:       " + names);       // [Anna, Bob, Carl, Dina, Eve, Fred]
        System.out.println("toSet:        " + depts);       // [Sales, HR, IT] (any order)
        System.out.println("toCollection: " + sortedDepts); // [HR, IT, Sales]
        try {
            readOnly.add("X");
        } catch (UnsupportedOperationException e) {
            System.out.println("collectingAndThen -> unmodifiable list");
        }

        // --- toMap: name -> salary
        Map<String, Integer> salaryByName = EMPLOYEES.stream()
                .collect(Collectors.toMap(Employee::getName, Employee::getSalary));
        System.out.println("toMap: " + salaryByName);

        // toMap with duplicate keys: dept appears several times -> exception
        try {
            EMPLOYEES.stream().collect(Collectors.toMap(Employee::getDept, Employee::getName));
        } catch (IllegalStateException e) {
            System.out.println("duplicate key -> " + e.getMessage());
        }

        // fix: a merge function. Here: sum salaries per dept
        Map<String, Integer> totalByDept = EMPLOYEES.stream()
                .collect(Collectors.toMap(Employee::getDept, Employee::getSalary, Integer::sum));
        System.out.println("toMap + merge: " + totalByDept);  // {Sales=2500, HR=6500, IT=15000}

        // merge function + map type: keep first-seen order
        Map<String, String> firstByDept = EMPLOYEES.stream()
                .collect(Collectors.toMap(Employee::getDept, Employee::getName,
                        (first, second) -> first, LinkedHashMap::new));
        System.out.println("toMap + LinkedHashMap: " + firstByDept); // {IT=Anna, HR=Carl, Sales=Eve}

        // --- joining
        System.out.println(EMPLOYEES.stream().map(Employee::getName)
                .collect(Collectors.joining(", ", "[", "]")));       // [Anna, Bob, Carl, Dina, Eve, Fred]

        // --- numbers
        Long count = EMPLOYEES.stream().collect(Collectors.counting());
        Integer total = EMPLOYEES.stream().collect(Collectors.summingInt(Employee::getSalary));
        Double avg = EMPLOYEES.stream().collect(Collectors.averagingInt(Employee::getSalary));
        Optional<Employee> richest = EMPLOYEES.stream()
                .collect(Collectors.maxBy(Comparator.comparingInt(Employee::getSalary)));
        IntSummaryStatistics stats = EMPLOYEES.stream()
                .collect(Collectors.summarizingInt(Employee::getSalary));
        System.out.println("count=" + count + " total=" + total + " avg=" + avg + " richest=" + richest.get());
        // count=6 total=24000 avg=4000.0 richest=Fred
        System.out.println(stats); // min=2500, max=6000, average=4000.0 ...

        // --- partitioningBy: always two keys, true and false
        Map<Boolean, List<Employee>> highPaid = EMPLOYEES.stream()
                .collect(Collectors.partitioningBy(e -> e.getSalary() >= 4000));
        System.out.println("partitioningBy: " + highPaid); // {false=[Carl, Dina, Eve], true=[Anna, Bob, Fred]}

        Map<Boolean, Long> highPaidCount = EMPLOYEES.stream()
                .collect(Collectors.partitioningBy(e -> e.getSalary() >= 10_000, Collectors.counting()));
        System.out.println("partitioningBy + counting: " + highPaidCount); // {false=6, true=0}, true is still there
    }
}
