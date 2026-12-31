package com.conduct.interview._25_coding._4_arrays.remove_duplicates_impl.sort_two_pointers;

import java.util.Arrays;

// Remove Duplicates — сортування + два вказівники
// Time O(n log n), Space O(1) додаткової пам'яті (якщо можна змінювати вхідний масив)
// ⚠️ порядок НЕ зберігається — результат відсортований

// Коли обирати: інтерв'юер каже "без додаткової пам'яті / без Set"
// Ідея: після сортування однакові числа стоять поруч -> дублікат = такий самий, як попередній унікальний
public class RemoveDuplicatesSort {

    public static void main(String[] args) {
        System.out.println(Arrays.toString(removeDuplicates(new int[]{4, 34, 56, 7, 3, 1, 3, 4}))); // [1, 3, 4, 7, 34, 56]
        System.out.println(Arrays.toString(removeDuplicates(new int[]{4, 5, 4, 2, 3, 5, 6})));      // [2, 3, 4, 5, 6]
        System.out.println(Arrays.toString(removeDuplicates(new int[]{0, 1, 0, 2})));               // [0, 1, 2]
        System.out.println(Arrays.toString(removeDuplicates(new int[]{})));                         // []
    }

    static int[] removeDuplicates(int[] array) {
        if (array.length == 0) {
            return array;
        }

        Arrays.sort(array);
        // сортує НА МІСЦІ — масив того, хто викликав, зміниться (саме тому Space O(1))

        int write = 1;
        // write — куди писати наступний унікальний; array[0] завжди унікальний, тому починаємо з 1
        for (int read = 1; read < array.length; read++) {
            // read — проходить по всіх елементах
            if (array[read] != array[write - 1]) {
                // порівнюємо з ОСТАННІМ ЗАПИСАНИМ унікальним, а не з array[read - 1]
                array[write++] = array[read];
            }
        }
        return Arrays.copyOf(array, write);
        // перші write елементів — унікальні; copyOf лише для зручного друку
        // (у LeetCode 26 замість цього повертають саме число write)
    }
}
