# Recursion — шпаргалка

---

### LC 509 — Fibonacci · Easy

**Рекурсивний** O(2^n) / O(n) — тільки для розуміння, не для продакшену:
```java
static int fibRecursive(int n) {
    if (n <= 0) return 0;
    if (n == 1) return 1;
    return fibRecursive(n - 1) + fibRecursive(n - 2);
}
```

**Ітеративний** O(n) / O(1) — правильний варіант:
```java
static long fibIterative(int n) {
    if (n <= 1) return n;
    long prev = 0, curr = 1;
    for (int i = 2; i <= n; i++) {
        long next = prev + curr;
        prev = curr; curr = next;
    }
    return curr;
}
// fibIterative(5) → 5
```

**Stream-варіант** O(n) / O(1):
```java
Stream.iterate(new long[]{0, 1}, f -> new long[]{f[1], f[0] + f[1]})
    .limit(n).map(f -> f[0]).forEach(System.out::println);
```
