package com.conduct.interview._25_coding._4_arrays.find_max.iterative;

// Find Max — ітеративно (основний варіант для співбесіди)
// Time O(n), Space O(1) — один прохід, масив не змінюється

// Ідея: беремо arr[0] як поточний max, далі порівнюємо з кожним наступним елементом
public class FindMaxIterative {

    public static void main(String[] args) {
        System.out.println(findMax(new int[]{10, 324, 45, 90, 7}));  // 324
        System.out.println(findMax(new int[]{-5, -3, -9}));          // -3 — працює і з від'ємними
        System.out.println(findMax(new int[]{42}));                  // 42 — один елемент
    }

    static int findMax(int[] arr) {
        if (arr == null || arr.length == 0) {
            throw new IllegalArgumentException("array is empty");
            // у порожнього масиву немає максимуму — краще впасти, ніж повернути "чарівне" число
        }

        int max = arr[0];
        // стартуємо з arr[0], а НЕ з 0 — інакше для {-5, -3, -9} отримаємо 0

        for (int i = 1; i < arr.length; i++) {
            if (arr[i] > max) {
                max = arr[i];
            }
        }
        return max;
    }
}
