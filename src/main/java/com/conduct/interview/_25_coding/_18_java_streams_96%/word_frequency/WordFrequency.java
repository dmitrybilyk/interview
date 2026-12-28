package com.conduct.interview._25_coding._18_java_streams.word_frequency;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

// Порахувати, скільки разів зустрічається кожне слово, і взяти топ-N
// Pattern: groupingBy(identity, counting), потім сортування entrySet
// Time O(n + m log m), де m — кількість різних слів; Space O(m)
public class WordFrequency {

    static Map<String, Long> count(String text) {
        return Arrays.stream(text.toLowerCase().split("\\W+"))
                // \\W+ — один або більше символів, що НЕ є літерою/цифрою (пробіли, коми, крапки)
                .filter(w -> !w.isEmpty())
                // порожнє слово з'являється, якщо текст починається з розділового знака
                .collect(Collectors.groupingBy(Function.identity(), TreeMap::new, Collectors.counting()));
    }

    static List<String> topWords(String text, int n) {
        return count(text).entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey())) // однакова частота -> за алфавітом
                .limit(n)
                .map(Map.Entry::getKey)
                .toList();
    }

    public static void main(String[] args) {
        String text = "The cat and the dog. The end, dog!";
        System.out.println(count(text));       // {and=1, cat=1, dog=2, end=1, the=3}
        System.out.println(topWords(text, 2)); // [the, dog]
    }
}
