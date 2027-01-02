# Basics — шпаргалка

---

### LC 412 — Fizz Buzz · Easy
**Ідея:** Перевіряємо `% 15` ПЕРШИМ, інакше 15 потрапить у "Fizz". O(n) / O(n)

```java
static List<String> fizzBuzz(int n) {
    List<String> result = new ArrayList<>();
    for (int i = 1; i <= n; i++) {
        if      (i % 15 == 0) result.add("FizzBuzz");
        else if (i % 3  == 0) result.add("Fizz");
        else if (i % 5  == 0) result.add("Buzz");
        else                  result.add(String.valueOf(i));
    }
    return result;
}
// fizzBuzz(5) → [1, 2, Fizz, 4, Buzz]
```

---

### Prime Number · Easy
**Ідея:** Якщо `n = a * b`, менший із множників ≤ sqrt(n), далі шукати немає сенсу. O(√n) / O(1)

```java
static boolean isPrime(int n) {
    if (n < 2) return false;
    for (int i = 2; (long) i * i <= n; i++) // (long) захищає від overflow біля MAX_VALUE
        if (n % i == 0) return false;
    return true;
}
// isPrime(2)=true, isPrime(49)=false, isPrime(Integer.MAX_VALUE)=true
```
