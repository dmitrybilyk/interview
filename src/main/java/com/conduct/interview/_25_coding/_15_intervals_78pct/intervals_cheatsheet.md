# Intervals — шпаргалка

---

### LC 56 — Merge Intervals · Medium
**Ідея:** Сортуємо за початком. Жадібно: якщо наступний інтервал перетинається з `current` — розширюємо кінець; ні — зберігаємо і беремо наступний. O(n log n) / O(n)

```java
static int[][] merge(int[][] intervals) {
    Arrays.sort(intervals, (a, b) -> a[0] - b[0]);
    List<int[]> result = new ArrayList<>();
    int[] current = intervals[0];
    for (int i = 1; i < intervals.length; i++) {
        if (intervals[i][0] <= current[1])
            current[1] = Math.max(current[1], intervals[i][1]); // зливаємо
        else { result.add(current); current = intervals[i]; }   // зберігаємо, беремо новий
    }
    result.add(current);
    return result.toArray(new int[0][]);
}
// [[1,3],[2,6],[8,10],[15,18]] → [[1,6],[8,10],[15,18]]
```
