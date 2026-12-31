package com.conduct.interview._25_coding._4_arrays.remove_duplicates_impl.hash_set;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

// Remove Duplicates — HashSet + вказівник запису (відповідь за замовчуванням)
// Time O(n), Space O(n) — порядок першої появи зберігається

// Ідея: set пам'ятає, що вже бачили; size — куди писати наступний унікальний елемент
public class RemoveDuplicatesHashSet {

    public static void main(String[] args) {
        System.out.println(Arrays.toString(removeDuplicates(new int[]{4, 34, 56, 7, 3, 1, 3, 4}))); // [4, 34, 56, 7, 3, 1]
        System.out.println(Arrays.toString(removeDuplicates(new int[]{4, 5, 4, 2, 3, 5, 6})));      // [4, 5, 2, 3, 6]
        System.out.println(Arrays.toString(removeDuplicates(new int[]{0, 1, 0, 2})));               // [0, 1, 2] — справжній 0 не губиться
        System.out.println(Arrays.toString(removeDuplicates(new int[]{1, 2, 3})));                  // [1, 2, 3] — останній елемент не пропущено
    }

    static int[] removeDuplicates(int[] array) {
        Set<Integer> seen = new HashSet<>();
        // HashSet, а не HashMap — нам потрібна лише наявність ключа, значення не потрібне
        int[] result = new int[array.length];
        int size = 0;
        // окремий вказівник запису: пишемо в result[size], а НЕ в result[i] — інакше будуть "дірки" з нулями

        for (int num : array) {
            // for-each проходить ВСІ елементи — немає ризику помилки з array.length - 1
            if (seen.add(num)) {
                // add() повертає false, якщо елемент уже є — перевірка і запис за один виклик
                result[size++] = num;
            }
        }
        return Arrays.copyOf(result, size);
        // обрізаємо масив до реальної кількості унікальних елементів
    }
}
