package com.conduct.interview._25_coding._4_arrays.remove_duplicates_impl.sorted_input;

import java.util.Arrays;

// Remove Duplicates — масив УЖЕ відсортований (LeetCode 26)
// Time O(n), Space O(1) — найкращий випадок: ні Set, ні сортування не потрібні

// Перше питання інтерв'юеру: "Масив відсортований?" Якщо так — це рішення
// Той самий алгоритм двох вказівників, що й у sort_two_pointers, але без Arrays.sort
public class RemoveDuplicatesSortedInput {

    public static void main(String[] args) {
        int[] array = {1, 1, 2, 3, 3, 3, 4};
        int k = removeDuplicates(array);
        System.out.println(k);                                        // 4 — кількість унікальних
        System.out.println(Arrays.toString(Arrays.copyOf(array, k))); // [1, 2, 3, 4]

        System.out.println(removeDuplicates(new int[]{0, 0, 0}));    // 1
        System.out.println(removeDuplicates(new int[]{}));           // 0
    }

    // Повертає кількість унікальних елементів k; перші k елементів масиву — унікальні
    // (контракт як у LeetCode 26: змінюємо масив на місці, нового не створюємо)
    static int removeDuplicates(int[] array) {
        if (array.length == 0) {
            return 0;
        }

        int write = 1;
        for (int read = 1; read < array.length; read++) {
            if (array[read] != array[write - 1]) {
                array[write++] = array[read];
            }
        }
        return write;
    }
}
