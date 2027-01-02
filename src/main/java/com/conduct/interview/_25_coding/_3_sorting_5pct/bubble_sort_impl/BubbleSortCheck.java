package com.conduct.interview._25_coding._3_sorting_5pct.bubble_sort_impl;

public class BubbleSortCheck {

    public static void main(String[] args) {
        int[] array = {5, 1, 6, 2, 3, 4};
        bubbleSort(array);
        for (int x : array) System.out.println(x);
    }

    // O(n²) time, O(1) space. Each pass bubbles the largest unsorted element to the right.
    public static void bubbleSort(int[] array) {
        int n = array.length;

        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                if (array[j] > array[j + 1]) {
                    int tmp = array[j];
                    array[j] = array[j + 1];
                    array[j + 1] = tmp;
                }
            }
        }
    }
}
