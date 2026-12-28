package com.conduct.interview._25_coding._4_arrays.find_max.recursive;

// Find Max — рекурсивно
// Time O(n), Space O(n) — кожен виклик лежить на стеку; на дуже великому масиві буде StackOverflowError

// Ідея: max(arr[0..n-1]) = більший з (arr[n-1], max(arr[0..n-2]))
// База рекурсії: масив з одного елемента — він і є max
public class FindMaxRecursive {

    public static void main(String[] args) {
        System.out.println(findMax(new int[]{10, 324, 45, 90, 7}));  // 324
        System.out.println(findMax(new int[]{-5, -3, -9}));          // -3
        System.out.println(findMax(new int[]{42}));                  // 42
    }

    static int findMax(int[] arr) {
        if (arr == null || arr.length == 0) {
            throw new IllegalArgumentException("array is empty");
        }
        return findMax(arr, arr.length);
    }

    private static int findMax(int[] arr, int n) {
        if (n == 1) {
            return arr[0];
        }
        return Math.max(arr[n - 1], findMax(arr, n - 1));
        // передаємо довжину n, а не копію масиву — без зайвої пам'яті на підмасиви
    }
}
