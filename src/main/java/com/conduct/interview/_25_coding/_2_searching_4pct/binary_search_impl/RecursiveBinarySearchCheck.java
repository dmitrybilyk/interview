package com.conduct.interview._25_coding._2_searching_3pct.binary_search_impl;

public class RecursiveBinarySearchCheck {

    public static int search(int[] arr, int low, int high, int target) {
        if (low > high) return -1;
        int mid = low + (high - low) / 2;
        if (arr[mid] == target) return mid;
        if (arr[mid] > target) return search(arr, low, mid - 1, target);
        return search(arr, mid + 1, high, target);
    }

    public static void main(String[] args) {
        int[] arr = {2, 4, 5, 7, 8};
        System.out.println(recursiveSearch(arr, 0, arr.length - 1, 7));  // 3
        System.out.println(recursiveSearch(arr, 0, arr.length - 1, 6));  // -1
    }

    private static int recursiveSearch(int[] arr, int lo, int hi, int target) {
        if (lo > hi) {
            return -1;
        }
        int mid = lo + (hi - lo) / 2;

        if (arr[mid] == target) {
            return mid;
        }

        if (arr[mid] > target) {
            return recursiveSearch(arr, lo, mid - 1, target);
        }
        return recursiveSearch(arr, mid + 1, hi, target);
    }
}
