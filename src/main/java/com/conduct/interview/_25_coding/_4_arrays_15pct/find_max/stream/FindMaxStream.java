package com.conduct.interview._25_coding._4_arrays.find_max.stream;

import java.util.Arrays;

// Find Max — Java 8 Stream
// Time O(n), Space O(1) — під капотом той самий один прохід

// Ідея: IntStream.max() повертає OptionalInt — він порожній, якщо масив порожній
public class FindMaxStream {

    public static void main(String[] args) {
        System.out.println(findMax(new int[]{10, 324, 45, 90, 7}));  // 324
        System.out.println(findMax(new int[]{-5, -3, -9}));          // -3
        System.out.println(findMax(new int[]{42}));                  // 42
    }

    static int findMax(int[] arr) {
        return Arrays.stream(arr)
                .max()
                .orElseThrow(() -> new IllegalArgumentException("array is empty"));
        // OptionalInt змушує явно вирішити, що робити з порожнім масивом
        // для List<Integer> / Integer[] дивись FindMaxStreamList.java
    }
}
