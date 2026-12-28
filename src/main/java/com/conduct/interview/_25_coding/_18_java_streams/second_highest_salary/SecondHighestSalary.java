package com.conduct.interview._25_coding._18_java_streams.second_highest_salary;

import java.util.*;

// Друга за величиною зарплата
// Pattern: distinct -> sorted за спаданням -> skip(1) -> findFirst
// Time O(n log n), Space O(n)
public class SecondHighestSalary {

    static OptionalInt secondHighest(int[] salaries) {
        return Arrays.stream(salaries)
                .distinct()                          // без цього [7, 7, 5] дало б 7, а не 5
                .boxed()                             // IntStream.sorted() не приймає Comparator
                .sorted(Comparator.reverseOrder())
                .skip(1)                             // пропускаємо найбільшу
                .mapToInt(Integer::intValue)
                .findFirst();                        // порожній, якщо різних зарплат менше двох
    }

    public static void main(String[] args) {
        System.out.println(secondHighest(new int[]{5000, 7000, 3000, 7000})); // OptionalInt[5000]
        System.out.println(secondHighest(new int[]{100, 100}));               // OptionalInt.empty
    }
}
