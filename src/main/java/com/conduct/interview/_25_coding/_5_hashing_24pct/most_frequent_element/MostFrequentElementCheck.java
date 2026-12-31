package com.conduct.interview._25_coding._5_hashing.most_frequent_element;

import java.util.HashMap;
import java.util.Map;

public class MostFrequentElementCheck {
    public static void main(String[] args) {
        int[] array = {4, 56, 3, 5, 3, 6, 3, 6};
        System.out.println(mostFrequentElement(array));
    }

    private static int mostFrequentElement(int[] array) {
        Map<Integer, Integer> frequencyMap = new HashMap<>();
        int mostFrequent = -1;
        int maxCount = -1;

        for (int item : array) {
            int count = frequencyMap.compute(item, (mapKey, mapValue) ->
                    mapValue == null ? 1: mapValue + 1);
            if (count > maxCount) {
                maxCount = count;
                mostFrequent = item;
            }
        }
        return mostFrequent;
    }
}
