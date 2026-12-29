package com.conduct.interview._25_coding._5_hashing.find_common;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FindCommonInUnsortedArraysCheck {
    public static void main(String[] args) {
        int[] array1 = {1, 2, 4, 6, 8, 10};
        int[] array2 = {1, 5, 7, 9, 10, 3};
        System.out.println(findCommonInUnSorted(array1, array2));
    }

    private static List<Integer> findCommonInUnSorted(int[] array1, int[] array2) {
        List<Integer> commonElements = new ArrayList<>();
        Set<Integer> commonSet = new HashSet<>();

        for (int item : array1) {
            commonSet.add(item);
        }

        for (int item : array2) {
            if (commonSet.contains(item)) {
                commonElements.add(item);
                commonSet.remove(item);
            }
        }

        return commonElements;
    }
}
