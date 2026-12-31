package com.conduct.interview._25_coding._4_arrays.remove_duplicates_impl.linked_hash_set;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public class RemoveDuplicatesLinkedHashSetCheck {
    public static void main(String[] args) {
        System.out.println(removeDuplicates(List.of(4, 34, 56, 7, 3, 1, 3, 4))); // [4, 34, 56, 7, 3, 1]
        System.out.println(removeDuplicates(List.of(0, 1, 0, 2)));               // [0, 1, 2]
    }

    private static List<Integer> removeDuplicates(List<Integer> list) {
        return new ArrayList<>(new LinkedHashSet<>(list));
    }
}
