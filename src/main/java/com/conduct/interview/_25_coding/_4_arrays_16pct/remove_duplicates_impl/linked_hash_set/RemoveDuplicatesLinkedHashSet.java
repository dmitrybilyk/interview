package com.conduct.interview._25_coding._4_arrays.remove_duplicates_impl.linked_hash_set;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

// Remove Duplicates — LinkedHashSet (коли дані вже в List)
// Time O(n), Space O(n) — порядок зберігається

// Ідея: LinkedHashSet = HashSet + пам'ятає порядок вставки
//   HashSet       -> дублікати прибрані, але порядок випадковий
//   LinkedHashSet -> дублікати прибрані, порядок як у вхідних даних
//   TreeSet       -> дублікати прибрані, елементи відсортовані (O(n log n))
public class RemoveDuplicatesLinkedHashSet {

    public static void main(String[] args) {
        System.out.println(removeDuplicates(List.of(4, 34, 56, 7, 3, 1, 3, 4))); // [4, 34, 56, 7, 3, 1]
        System.out.println(removeDuplicates(List.of(4, 5, 4, 2, 3, 5, 6)));      // [4, 5, 2, 3, 6]
        System.out.println(removeDuplicates(List.of(0, 1, 0, 2)));               // [0, 1, 2]
    }

    static List<Integer> removeDuplicates(List<Integer> list) {
        return new ArrayList<>(new LinkedHashSet<>(list));
        // конструктор LinkedHashSet додає всі елементи по черзі — повтори просто ігноруються
        // загортаємо назад у ArrayList, бо зазвичай далі потрібен саме List (індекси, get(i))
    }
}
