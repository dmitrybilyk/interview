package com.conduct.interview._25_coding._5_hashing_24pct.group_anagrams_impl;

import java.util.*;

// LC 49 — Group Anagrams
// Ідея: в анаграм однакові відсортовані літери ("eat", "tea" -> "aet") — це і є ключ мапи
// Time O(n * k log k), де k — довжина слова; Space O(n * k)
public class GroupAnagrams {

    static List<List<String>> groupAnagrams(String[] words) {
        Map<String, List<String>> groups = new LinkedHashMap<>();
        // LinkedHashMap лише для передбачуваного порядку груп; для LeetCode вистачить HashMap
        for (String word : words) {
            char[] chars = word.toCharArray();
            Arrays.sort(chars);
            String key = new String(chars);
            // сам char[] ключем бути не може: масиви не перевизначають equals/hashCode
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(word);
//            groups.computeIfAbsent(key, k -> new ArrayList<>());
        }
        return new ArrayList<>(groups.values());
    }

    public static void main(String[] args) {
        System.out.println(groupAnagrams(new String[]{"eat", "tea", "tan", "ate", "nat", "bat"})); // [[eat, tea, ate], [tan, nat], [bat]]
    }
}
