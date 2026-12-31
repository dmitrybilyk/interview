package com.conduct.interview._25_coding._4_arrays_16pct.merge_sorted_arrays_impl;

import java.util.Arrays;

// LC 88 — Merge Sorted Array
// Задача: a має m чисел і вільне місце в кінці, b має n чисел; злити b в a
// Ідея: заповнюємо З КІНЦЯ, щоб не затерти ще не прочитані елементи a
// Time O(m + n), Space O(1)
public class MergeSortedArrays {

    static int[] merge(int[] a, int m, int[] b, int n) {
        int i = m - 1, j = n - 1, write = m + n - 1;
        while (j >= 0) {
            // коли b закінчився, залишок a вже стоїть на своїх місцях
            if (i >= 0 && a[i] > b[j]) {
                a[write--] = a[i--];
            } else {
                a[write--] = b[j--];
            }
        }
        return a;
    }

    public static void main(String[] args) {
        System.out.println(Arrays.toString(merge(new int[]{1, 2, 3, 0, 0, 0}, 3, new int[]{2, 5, 6}, 3))); // [1, 2, 2, 3, 5, 6]
        System.out.println(Arrays.toString(merge(new int[]{4, 0}, 1, new int[]{1}, 1)));                   // [1, 4]
    }
}
