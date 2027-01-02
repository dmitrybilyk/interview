package com.conduct.interview._25_coding._5_hashing_24pct.group_anagrams_impl;

import java.util.*;

// LC 49 — Group Anagrams
// Ідея: в анаграм однакові відсортовані літери ("eat", "tea" -> "aet") — це і є ключ мапи
// Time O(n * k log k), де k — довжина слова; Space O(n * k)
public class GroupAnagramsCheck {

    static List<List<String>> groupAnagrams(String[] words) {
        Map<String, List<String>> map = new HashMap<>();

        for (String word : words) {
            char[] charArray = word.toCharArray();
            Arrays.sort(charArray);
            String key = Arrays.toString(charArray);

            map.computeIfAbsent(key, k -> new ArrayList<>()).add(word);
        }

        return new ArrayList<>(map.values());
    }

    public static void main(String[] args) {
        System.out.println(groupAnagrams(new String[]{"eat", "tea", "tan", "ate", "nat", "bat"})); // [[eat, tea, ate], [tan, nat], [bat]]
    }
}
