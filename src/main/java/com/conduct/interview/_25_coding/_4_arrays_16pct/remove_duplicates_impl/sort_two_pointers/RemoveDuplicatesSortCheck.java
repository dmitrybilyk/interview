package com.conduct.interview._25_coding._4_arrays.remove_duplicates_impl.sort_two_pointers;

import java.util.Arrays;

public class RemoveDuplicatesSortCheck {
    public static void main(String[] args) {
        System.out.println(Arrays.toString(removeDuplicates(new int[]{4, 34, 56, 7, 3, 1, 3, 4})));
        System.out.println(Arrays.toString(removeDuplicates(new int[]{4, 5, 4, 2, 3, 5, 6})));
        System.out.println(Arrays.toString(removeDuplicates(new int[]{0, 1, 0, 2})));
    }

    private static int[] removeDuplicates(int[] array) {
        int[] result = new int[array.length];

        Arrays.sort(array);

        int write = 1;

        for (int read = 1; read < array.length; read++) {
            if (array[read] != array[write - 1]) {
                array[write++] = array[read];
            }
        }

        return Arrays.copyOf(array, write);
    }
}
