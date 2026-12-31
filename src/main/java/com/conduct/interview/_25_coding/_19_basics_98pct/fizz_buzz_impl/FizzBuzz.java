package com.conduct.interview._25_coding._19_basics.fizz_buzz_impl;

import java.util.*;

// LC 412 — Fizz Buzz
// Ділиться на 3 -> Fizz, на 5 -> Buzz, на обидва -> FizzBuzz, інакше саме число
// Time O(n), Space O(n) під результат
public class FizzBuzz {

    static List<String> fizzBuzz(int n) {
        List<String> result = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            if (i % 15 == 0) {
                // 15 = 3 * 5; цю умову перевіряємо ПЕРШОЮ, інакше 15 потрапить у Fizz
                result.add("FizzBuzz");
            } else if (i % 3 == 0) {
                result.add("Fizz");
            } else if (i % 5 == 0) {
                result.add("Buzz");
            } else {
                result.add(String.valueOf(i));
            }
        }
        return result;
    }

    public static void main(String[] args) {
        System.out.println(fizzBuzz(5));          // [1, 2, Fizz, 4, Buzz]
        System.out.println(fizzBuzz(15).get(14)); // FizzBuzz
    }
}
