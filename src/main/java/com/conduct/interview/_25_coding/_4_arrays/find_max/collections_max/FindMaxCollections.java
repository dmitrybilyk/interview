package com.conduct.interview._25_coding._4_arrays.find_max.collections_max;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

// Find Max — Collections.max()
// Time O(n), Space O(n) — бо int[] треба перетворити на List<Integer> (boxing)

// Ідея: Collections.max працює з колекціями об'єктів, не з примітивним int[]
public class FindMaxCollections {

    public static void main(String[] args) {
        System.out.println(findMax(new int[]{10, 324, 45, 90, 7}));  // 324
        System.out.println(findMax(new int[]{-5, -3, -9}));          // -3

        List<Integer> list = List.of(10, 324, 45);
        System.out.println(Collections.max(list));                   // 324 — якщо дані вже в List, це найкоротший варіант
    }

    static int findMax(int[] arr) {
        if (arr == null || arr.length == 0) {
            throw new IllegalArgumentException("array is empty");
            // Collections.max на порожньому списку кидає NoSuchElementException
        }

        List<Integer> list = Arrays.stream(arr).boxed().toList();
        // Arrays.asList(arr) тут НЕ спрацює: для int[] він дасть List<int[]> з одним елементом
        return Collections.max(list);
    }
}
