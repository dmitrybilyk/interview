package com.conduct.interview._25_coding._4_arrays.remove_duplicates_impl.sorted_input;

public class RemoveDuplicatesSortedInputCheck {
    public static void main(String[] args) {
        System.out.println(removeDuplicates(new int[]{1, 1, 2, 3, 3, 3, 4})); // 4
        System.out.println(removeDuplicates(new int[]{0, 0, 0}));             // 1
        System.out.println(removeDuplicates(new int[]{}));                    // 0
    }

    private static int removeDuplicates(int[] array) {
        int write = 1;

        for(int read = 1; read < array.length; read++) {
            if (array[read] != array[write - 1]) {
                array[write++] = array[read];
            }
        }
        return write;
    }
}
