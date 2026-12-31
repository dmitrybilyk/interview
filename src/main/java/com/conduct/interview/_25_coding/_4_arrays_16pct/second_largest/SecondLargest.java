package com.conduct.interview._25_coding._4_arrays.second_largest;

// Second Largest Element — класичне продовження задачі "find max"
// Time O(n), Space O(1) — один прохід, без сортування

// Ідея: тримаємо два числа — max і second. Для кожного елемента:
//   більший за max            -> старий max стає second, елемент стає max
//   між second і max (не рівний max) -> елемент стає second
public class SecondLargest {

    public static void main(String[] args) {
        System.out.println(secondLargest(new int[]{10, 324, 45, 90, 7}));  // 90
        System.out.println(secondLargest(new int[]{5, 5, 3}));             // 3  — дублікати max не рахуються
        System.out.println(secondLargest(new int[]{-5, -3, -9}));          // -5 — працює і з від'ємними
    }

    static int secondLargest(int[] arr) {
        int max = Integer.MIN_VALUE;
        int second = Integer.MIN_VALUE;
        // стартуємо з найменшого можливого int, а НЕ з 0 — інакше зламаються від'ємні числа

        for (int num : arr) {
            if (num > max) {
                second = max;
                max = num;
                // новий максимум: попередній max "з'їжджає" на друге місце
            } else if (num > second && num != max) {
                second = num;
                // не новий максимум, але кращий за поточний second; num != max відсікає дублікати max
            }
        }

        if (second == Integer.MIN_VALUE) {
            throw new IllegalArgumentException("No second largest: need at least 2 different values");
            // масив порожній, з одного елемента або всі однакові ({5, 5, 5})
        }
        return second;
    }
}
