package com.conduct.interview._25_coding._18_java_streams.first_non_repeated_char;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

// Перший символ, що зустрічається рівно один раз
// Pattern: groupingBy у LinkedHashMap — вона зберігає порядок вставки, HashMap — ні
// Time O(n), Space O(різних символів)
public class FirstNonRepeatedChar {

    static Optional<Character> find(String s) {
        return s.chars()                    // IntStream кодів символів
                .mapToObj(c -> (char) c)    // Stream<Character>
                .collect(Collectors.groupingBy(Function.identity(), LinkedHashMap::new, Collectors.counting()))
                .entrySet().stream()
                .filter(e -> e.getValue() == 1)
                .map(Map.Entry::getKey)
                .findFirst();
    }

    public static void main(String[] args) {
        System.out.println(find("swiss")); // Optional[w]
        System.out.println(find("aabb"));  // Optional.empty
    }
}
