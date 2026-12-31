package com.conduct.interview._25_coding._5_hashing.contains_duplicate_impl;

import java.util.HashSet;
import java.util.Set;

public class ContainsDuplicateCheck {
    public static void main(String[] args) {
        System.out.println(containsDuplicateCheck(new int[]{4, 6, 2, 4}));
    }

    private static boolean containsDuplicateCheck(int[] ints) {
        Set<Integer> seen = new HashSet<>();
        for (Integer i : ints) {
            if (!seen.add(i)) {
                return true;
            }
        }
        return false;
    }
}
