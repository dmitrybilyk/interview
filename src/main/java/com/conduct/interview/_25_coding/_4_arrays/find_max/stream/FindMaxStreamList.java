package com.conduct.interview._25_coding._4_arrays.find_max.stream;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.ToIntFunction;

// Find Max — Stream для List<Integer> та Integer[] (об'єкти, а не примітиви)
// Time O(n), Space O(1)

// Різниця з int[]:
//   int[]         -> Arrays.stream(arr) дає IntStream      -> .max() без аргументів, повертає OptionalInt
//   List<Integer> -> list.stream()      дає Stream<Integer> -> .max(Comparator) обов'язковий, повертає Optional<Integer>
// Stream об'єктів не знає, як їх порівнювати (це міг би бути Stream<User>), тому просить правило порівняння
public class FindMaxStreamList {

    public static void main(String[] args) {
        List<Integer> list = List.of(10, 324, 45, 90, 7);
        System.out.println(findMax(list));                           // 324
        System.out.println(findMax(List.of(-5, -3, -9)));            // -3

        Integer[] boxed = {10, 324, 45, 90, 7};
        System.out.println(findMax(boxed));                          // 324

        // інші способи передати Comparator — результат той самий:
        System.out.println(list.stream().max(Comparator.naturalOrder()).orElseThrow());  // 324
        System.out.println(list.stream().max((a, b) -> Integer.compare(a, b)).orElseThrow()); // 324 — те саме, що Integer::compare

        // або перейти на IntStream і викликати max() без Comparator:
        System.out.println(list.stream().mapToInt(Integer::intValue).max().orElseThrow()); // 324
        System.out.println(list.stream().mapToInt(new ToIntFunction<Integer>() {
            @Override
            public int applyAsInt(Integer value) {
                return value;
            }
        })); // 324
    }

    static int findMax(List<Integer> list) {
        return list.stream()
                .max(Integer::compare)
                // Integer::compare — посилання на метод, скорочення для (a, b) -> Integer.compare(a, b)
                .orElseThrow(() -> new IllegalArgumentException("list is empty"));
    }

    static int findMax(Integer[] arr) {
        return Arrays.stream(arr)
                // для Integer[] Arrays.stream дає Stream<Integer>, а не IntStream — тому теж потрібен Comparator
                .max(Integer::compare)
                .orElseThrow(() -> new IllegalArgumentException("array is empty"));
    }
}
