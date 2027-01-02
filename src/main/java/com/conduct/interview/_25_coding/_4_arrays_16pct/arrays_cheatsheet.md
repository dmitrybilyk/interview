# Arrays — шпаргалка

---

### LC 283 — Move Zeroes · Easy
**Ідея:** `write` — куди класти наступне ненульове. При кожному ненулі міняємо місцями `nums[write]` і `nums[read]`, write++. O(n) / O(1)

```java
static int[] moveZeroes(int[] nums) {
    int write = 0;
    for (int read = 0; read < nums.length; read++) {
        if (nums[read] != 0) {
            int tmp = nums[write]; nums[write] = nums[read]; nums[read] = tmp;
            write++;
        }
    }
    return nums;
}
// [0,1,0,3,12] → [1,3,12,0,0]
```

---

### LC 268 — Missing Number · Easy
**Ідея:** Очікувана сума `0..n = n*(n+1)/2`. Різниця між очікуваною і реальною — відповідь. O(n) / O(1)

```java
static int missingNumber(int[] nums) {
    long expected = (long) nums.length * (nums.length + 1) / 2;
    for (int n : nums) expected -= n;
    return (int) expected;
}
// [3,0,1] → 2
```

---

### LC 88 — Merge Sorted Array · Easy
**Ідея:** Заповнюємо з КІНЦЯ, щоб не затерти ще не прочитані елементи. O(m+n) / O(1)

```java
static void merge(int[] a, int m, int[] b, int n) {
    int i = m - 1, j = n - 1, write = m + n - 1;
    while (j >= 0) {
        if (i >= 0 && a[i] > b[j]) a[write--] = a[i--];
        else                        a[write--] = b[j--];
    }
}
// a=[1,2,3,0,0,0] m=3, b=[2,5,6] n=3 → [1,2,2,3,5,6]
```

---

### LC 238 — Product of Array Except Self · Medium
**Ідея:** Два проходи без ділення. Прохід→: `result[i]` = prefix (добуток зліва). Прохід←: множимо на suffix = добуток справа. O(n) / O(1)

```java
static int[] productExceptSelf(int[] nums) {
    int n = nums.length;
    int[] result = new int[n];
    result[0] = 1;
    for (int i = 1; i < n; i++)
        result[i] = result[i - 1] * nums[i - 1];   // prefix

    int suffix = 1;
    for (int i = n - 1; i >= 0; i--) {
        result[i] *= suffix;
        suffix *= nums[i];                           // suffix оновлюємо ПІСЛЯ використання
    }
    return result;
}
// [1,2,3,4] → [24,12,8,6]
```

---

### LC 26 — Remove Duplicates from Sorted Array · Easy
**Ідея:** `write` — позиція наступного унікального. Якщо `read` відрізняється від `array[write-1]` — записуємо. O(n) / O(1)

```java
static int removeDuplicates(int[] array) {
    if (array.length == 0) return 0;
    int write = 1;
    for (int read = 1; read < array.length; read++) {
        if (array[read] != array[write - 1])
            array[write++] = array[read];
    }
    return write;
}
// [1,1,2,3,3] → k=3, array=[1,2,3,...]
```
