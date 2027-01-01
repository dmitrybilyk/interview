package com.conduct.interview._25_coding._4_arrays_16pct.missing_number_impl;

// LC 268 — Missing Number
// Задача: у масиві n різних чисел з діапазону [0..n], одного бракує — знайти його
// Ідея: сума 0..n = n * (n + 1) / 2; різниця з реальною сумою і є відповіддю
// Time O(n), Space O(1)
public class MissingNumber {

    static int missingNumber(int[] nums) {
        long expected = (long) nums.length * (nums.length + 1) / 2;
        // long — щоб сума не переповнила int
        for (int n : nums) {
            expected -= n;
        }
        return (int) expected;
    }

    public static void main(String[] args) {
        System.out.println(missingNumber(new int[]{3, 0, 1})); // 2
        System.out.println(missingNumber(new int[]{0, 1}));    // 2
        System.out.println(missingNumber(new int[]{1}));       // 0
    }
}
