package com.conduct.interview._25_coding._4_arrays.remove_duplicates_impl.stream_distinct;

import java.util.Arrays;

// Remove Duplicates — Java 8 Stream distinct()
// Time O(n), Space O(n) — порядок зберігається

// Ідея: distinct() всередині використовує той самий підхід із set, тільки ховає його
// У реальному коді — найкоротший варіант; на співбесіді спочатку покажи ручний (hash_set)
public class RemoveDuplicatesStream {

    public static void main(String[] args) {
        System.out.println(Arrays.toString(removeDuplicates(new int[]{4, 34, 56, 7, 3, 1, 3, 4}))); // [4, 34, 56, 7, 3, 1]
        System.out.println(Arrays.toString(removeDuplicates(new int[]{4, 5, 4, 2, 3, 5, 6})));      // [4, 5, 2, 3, 6]
        System.out.println(Arrays.toString(removeDuplicates(new int[]{0, 1, 0, 2})));               // [0, 1, 2]
    }

    static int[] removeDuplicates(int[] array) {
        return Arrays.stream(array)
                .distinct()
                // для впорядкованого потоку (масив) distinct() залишає ПЕРШУ появу кожного елемента
                .toArray();
    }
}
