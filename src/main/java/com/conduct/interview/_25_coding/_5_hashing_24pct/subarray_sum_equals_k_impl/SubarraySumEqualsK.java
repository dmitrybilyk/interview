package com.conduct.interview._25_coding._5_hashing.subarray_sum_equals_k_impl;

import java.util.*;

// LC 560 — Subarray Sum Equals K
// Задача: кількість неперервних підмасивів із сумою k
// Pattern: prefix sum + HashMap. Сума [i..j] = prefix(j) - prefix(i-1),
// тож для кожного j рахуємо, скільки разів уже траплявся prefix(j) - k
// Ковзне вікно тут НЕ працює, бо числа можуть бути від'ємними
// Time O(n), Space O(n)
public class SubarraySumEqualsK {

    static int subarraySum(int[] nums, int k) {
        Map<Integer, Integer> seen = new HashMap<>(); // префіксна сума -> скільки разів траплялась
        seen.put(0, 1);
        // порожній префікс: потрібен для підмасивів, що починаються з індексу 0
        int sum = 0, count = 0;
        for (int n : nums) {
            sum += n;
            count += seen.getOrDefault(sum - k, 0);
            seen.merge(sum, 1, Integer::sum); // додаємо ПІСЛЯ перевірки, інакше k = 0 рахує порожній підмасив
        }
        return count;
    }

    public static void main(String[] args) {
        System.out.println(subarraySum(new int[]{1, 1, 1}, 2));     // 2
        System.out.println(subarraySum(new int[]{1, 2, 3}, 3));     // 2
        System.out.println(subarraySum(new int[]{1, -1, 0}, 0));    // 3
    }
}
