# Heaps — шпаргалка

---

### LC 215 — Kth Largest Element in an Array · Medium
**Ідея:** Min-heap розміром рівно `k`. Корінь = найменший з k найбільших = k-й найбільший. При `size > k` викидаємо мінімум. O(n log k) / O(k)

```java
static int findKthLargest(int[] nums, int k) {
    PriorityQueue<Integer> minHeap = new PriorityQueue<>(); // min-heap за замовчуванням
    for (int n : nums) {
        minHeap.offer(n);
        if (minHeap.size() > k) minHeap.poll(); // викидаємо найменший
    }
    return minHeap.peek(); // корінь = k-й найбільший
}
// [3,2,1,5,6,4], k=2 → 5
```

**Max-heap** (для k-го найменшого):
```java
PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Comparator.reverseOrder());
```
