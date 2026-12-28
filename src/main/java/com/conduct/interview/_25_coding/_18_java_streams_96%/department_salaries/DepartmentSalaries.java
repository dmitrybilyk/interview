package com.conduct.interview._25_coding._18_java_streams.department_salaries;

import java.util.*;
import java.util.stream.Collectors;

// Найвища, середня зарплата та кількість людей по відділах — найпопулярніша задача на Stream API
// Pattern: groupingBy(ключ, downstream-колектор) — downstream вирішує, що зробити з кожною групою
// Time O(n), Space O(кількість відділів)
public class DepartmentSalaries {
    record Employee(String name, String department, int salary) {}

    static Map<String, Integer> maxSalary(List<Employee> employees) {
        // toMap з merge-функцією: якщо відділ уже є — залишаємо більшу зарплату
        // TreeMap — щоб відділи були відсортовані
        return employees.stream()
                .collect(Collectors.toMap(Employee::department, Employee::salary, Integer::max, TreeMap::new));
    }

    static Map<String, String> topEarner(List<Employee> employees) {
        // maxBy повертає Optional, тому collectingAndThen дістає з нього ім'я (група ніколи не порожня)
        return employees.stream()
                .collect(Collectors.groupingBy(Employee::department, TreeMap::new,
                        Collectors.collectingAndThen(
                                Collectors.maxBy(Comparator.comparingInt(Employee::salary)),
                                e -> e.orElseThrow().name())));
    }

    static Map<String, Double> averageSalary(List<Employee> employees) {
        return employees.stream()
                .collect(Collectors.groupingBy(Employee::department, TreeMap::new,
                        Collectors.averagingInt(Employee::salary)));
    }

    static Map<String, Long> headCount(List<Employee> employees) {
        return employees.stream()
                .collect(Collectors.groupingBy(Employee::department, TreeMap::new, Collectors.counting()));
    }

    public static void main(String[] args) {
        List<Employee> employees = List.of(
                new Employee("Anna", "IT", 5000),
                new Employee("Bob", "IT", 7000),
                new Employee("Carl", "HR", 3000),
                new Employee("Dina", "HR", 4000),
                new Employee("Eva", "HR", 2000));

        System.out.println(maxSalary(employees));     // {HR=4000, IT=7000}
        System.out.println(topEarner(employees));     // {HR=Dina, IT=Bob}
        System.out.println(averageSalary(employees)); // {HR=3000.0, IT=6000.0}
        System.out.println(headCount(employees));     // {HR=3, IT=2}
    }
}
