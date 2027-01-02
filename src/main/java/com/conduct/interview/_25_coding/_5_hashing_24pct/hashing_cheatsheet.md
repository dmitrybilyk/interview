# Hashing — шпаргалка

---

### LC 217 — Contains Duplicate · Easy
**Ідея:** `HashSet.add()` повертає `false` якщо елемент вже є → дублікат знайдено. O(n) / O(n)

```java
static boolean containsDuplicate(int[] nums) {
    Set<Integer> seen = new HashSet<>();
    for (int n : nums)
        if (!seen.add(n)) return true;
    return false;
}
// [1,2,3,1] → true
```

---

### LC 1 — Two Sum · Easy
**Ідея:** HashMap `значення → індекс`. Для кожного `x` шукаємо `complement = target − x` в мапі. O(n) / O(n)

```java
static String twoSum(int[] ar, int target) {
    Map<Integer, Integer> map = new HashMap<>();
    for (int i = 0; i < ar.length; i++) {
        int complement = target - ar[i];
        if (map.containsKey(complement)) return map.get(complement) + "," + i;
        map.put(ar[i], i);
    }
    return "";
}
// [3,5,2,1], target=5 → "0,2"
```

---

### LC 347 — Top K Frequent Elements · Medium
**Ідея:** Bucket sort: `bucket[f]` = список чисел з частотою `f`. Обходимо з кінця і беремо k штук. O(n) / O(n)

```java
static int[] topKFrequent(int[] nums, int k) {
    Map<Integer, Integer> freq = new HashMap<>();
    for (int n : nums) freq.merge(n, 1, Integer::sum);

    List<Integer>[] bucket = new List[nums.length + 1];
    for (var e : freq.entrySet()) {
        int f = e.getValue();
        if (bucket[f] == null) bucket[f] = new ArrayList<>();
        bucket[f].add(e.getKey());
    }

    int[] result = new int[k];
    int idx = 0;
    for (int f = bucket.length - 1; f >= 0 && idx < k; f--)
        if (bucket[f] != null)
            for (int n : bucket[f]) { result[idx++] = n; if (idx == k) break; }
    return result;
}
// [5,3,3,4,4,4,5,5,4], k=2 → [4,5]
```

---

### LC 49 — Group Anagrams · Medium
**Ідея:** У анаграм однакові відсортовані літери ("eat","tea" → "aet") — це ключ мапи. O(n·k log k) / O(n·k)

```java
static List<List<String>> groupAnagrams(String[] words) {
    Map<String, List<String>> groups = new HashMap<>();
    for (String word : words) {
        char[] chars = word.toCharArray();
        Arrays.sort(chars);
        groups.computeIfAbsent(new String(chars), k -> new ArrayList<>()).add(word);
    }
    return new ArrayList<>(groups.values());
}
// ["eat","tea","tan","ate","nat","bat"] → [[eat,tea,ate],[tan,nat],[bat]]
```

---

### LC 560 — Subarray Sum Equals K · Medium
**Ідея:** Prefix sum + HashMap. `sum[i..j] = prefix(j) − prefix(i−1)`. Для кожного j рахуємо, скільки разів траплявся `prefix(j) − k`. Ковзне вікно тут не працює (є від'ємні числа). O(n) / O(n)

```java
static int subarraySum(int[] nums, int k) {
    Map<Integer, Integer> seen = new HashMap<>();
    seen.put(0, 1); // порожній префікс
    int sum = 0, count = 0;
    for (int n : nums) {
        sum += n;
        count += seen.getOrDefault(sum - k, 0);
        seen.merge(sum, 1, Integer::sum); // додаємо ПІСЛЯ перевірки
    }
    return count;
}
// [1,1,1], k=2 → 2
```
