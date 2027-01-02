# Concurrency — шпаргалка

---

### Odd/Even Threads · Medium
**Ідея:** Спільний монітор + `wait/notifyAll`. `wait()` у циклі `while` (не `if`) — захист від spurious wakeup. O(n) / O(1)

```java
class OddEvenThreads {
    private final int max;
    private int current = 1;

    OddEvenThreads(int max) { this.max = max; }

    synchronized void print(int remainder) {
        while (current <= max) {
            if (current % 2 != remainder) {
                try { wait(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
            } else {
                System.out.print(current++ + " ");
                notifyAll();
            }
        }
    }

    static void run(int max) throws InterruptedException {
        OddEvenThreads task = new OddEvenThreads(max);
        Thread odd  = new Thread(() -> task.print(1));
        Thread even = new Thread(() -> task.print(0));
        odd.start(); even.start();
        odd.join();  even.join();
    }
}
// run(10) → 1 2 3 4 5 6 7 8 9 10
```
