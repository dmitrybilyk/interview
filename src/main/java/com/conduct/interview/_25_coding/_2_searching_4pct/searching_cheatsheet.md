# Searching — шпаргалка

---

### LC 704 — Binary Search · Easy
**Ідея:** Ділимо вікно навпіл, відкидаємо половину де target немає.
`mid = lo + (hi−lo)/2` захищає від overflow. O(log n) / O(1)

```java
static int search(int[] nums, int target) {
    int lo = 0, hi = nums.length - 1;
    while (lo <= hi) {
        int mid = lo + (hi - lo) / 2;
        if      (nums[mid] == target) return mid;
        else if (nums[mid] < target)  lo = mid + 1;
        else                          hi = mid - 1;
    }
    return -1;
}
// search([-1,0,3,5,9,12], 9) → 4
```

---

### Binary Search — рекурсивний варіант · Easy
**Ідея:** Той самий поділ, але рекурсивно. O(log n) / O(log n) — стек рекурсії.

```java
static int search(int[] arr, int lo, int hi, int target) {
    if (lo > hi) return -1;
    int mid = lo + (hi - lo) / 2;
    if (arr[mid] == target) return mid;
    if (arr[mid] > target)  return search(arr, lo, mid - 1, target);
    return search(arr, mid + 1, hi, target);
}
// search(arr, 0, arr.length - 1, target)
```
