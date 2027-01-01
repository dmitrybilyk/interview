package com.conduct.interview._25_coding._4_arrays_16pct.move_zeroes_impl;

import java.util.Arrays;

// LC 283 — Move Zeroes
// Задача: перемістити нулі в кінець, зберігши порядок решти, без нового масиву
// Pattern: read/write pointers — write показує, куди ставити наступне ненульове число
// Time O(n), Space O(1)
public class MoveZeroes {

    static int[] moveZeroes(int[] nums) {
        int write = 0;
        for (int read = 0; read < nums.length; read++) {
            if (nums[read] != 0) {
                int temp = nums[write];
                nums[write] = nums[read];
                nums[read] = temp;
                write++;
                // усе ліворуч від write — ненульове й у правильному порядку
            }
        }
        return nums;
    }

    public static void main(String[] args) {
        System.out.println(Arrays.toString(moveZeroes(new int[]{0, 1, 0, 3, 12}))); // [1, 3, 12, 0, 0]
        System.out.println(Arrays.toString(moveZeroes(new int[]{0, 0})));           // [0, 0]
    }
}
