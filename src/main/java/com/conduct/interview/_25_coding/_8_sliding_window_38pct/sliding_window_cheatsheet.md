# Sliding Window — шпаргалка

---

### LC 121 — Best Time to Buy and Sell Stock · Easy
**Ідея:** Йдемо по цінах, пам'ятаємо мінімум зліва. Прибуток = `price − minPrice`. O(n) / O(1)

```java
static int maxProfit(int[] prices) {
    int maxProfit = 0, minPrice = Integer.MAX_VALUE;
    for (int price : prices) {
        if (price < minPrice) minPrice = price;
        maxProfit = Math.max(maxProfit, price - minPrice);
    }
    return maxProfit;
}
// [7,1,3,4,6] → 5
```

---

### LC 3 — Longest Substring Without Repeating Characters · Medium
**Ідея:** Вікно `[left..right]`. При повторному символі `left` стрибає одразу за попереднє входження. O(n) / O(n)

```java
static int lengthOfLongestSubstring(String s) {
    Map<Character, Integer> lastIndex = new HashMap<>();
    int left = 0, best = 0;
    for (int right = 0; right < s.length(); right++) {
        char c = s.charAt(right);
        if (lastIndex.containsKey(c) && lastIndex.get(c) >= left)
            left = lastIndex.get(c) + 1;
        lastIndex.put(c, right);
        best = Math.max(best, right - left + 1);
    }
    return best;
}
// "abcabcbb" → 3
```
