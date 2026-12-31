package com.conduct.interview._25_coding._4_arrays.remove_duplicates_impl.hash_set;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class RemoveDuplicatesHashSetCheck {
    public static void main(String[] args) {
        System.out.println(Arrays.toString(removeDuplicates(new int[]{4, 34, 56, 7, 3, 1, 3, 4})));
        System.out.println(Arrays.toString(removeDuplicates(new int[]{4, 5, 4, 2, 3, 5, 6})));
        System.out.println(Arrays.toString(removeDuplicates(new int[]{0, 1, 0, 2})));
    }

    private static int[] removeDuplicates(int[] array) {
        Set<Integer> seen = new HashSet<>();
        int[] result = new int[array.length];

        int index = 0;
        for (int item : array) {
            if (seen.add(item)) {
                result[index++] = item;
            }
        }
        return result;
    }
}
