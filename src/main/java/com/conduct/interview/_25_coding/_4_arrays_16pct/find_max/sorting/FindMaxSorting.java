package com.conduct.interview._25_coding._4_arrays.find_max.sorting;

import java.util.Arrays;

// Find Max — через сортування
// Time O(n log n), Space O(n) з копією — ГІРШЕ за ітеративний O(n)

// Ідея: після сортування за зростанням max — останній елемент
// На співбесіді: показати, що знаєш, і пояснити, чому так робити НЕ варто, якщо потрібен лише max
public class FindMaxSorting {

    public static void main(String[] args) {
        int[] arr = {10, 324, 45, 90, 7};
        System.out.println(findMax(arr));                            // 324
        System.out.println(Arrays.toString(arr));                    // [10, 324, 45, 90, 7] — оригінал не змінено
        System.out.println(findMax(new int[]{-5, -3, -9}));          // -3
    }

    static int findMax(int[] arr) {
        if (arr == null || arr.length == 0) {
            throw new IllegalArgumentException("array is empty");
        }

        int[] copy = arr.clone();
        // Arrays.sort сортує НА МІСЦІ — без копії ми зіпсували б масив того, хто викликав
        Arrays.sort(copy);
        return copy[copy.length - 1];
    }
}
