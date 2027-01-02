# Stack — шпаргалка

---

### LC 20 — Valid Parentheses · Easy
**Ідея:** Відкриваюча дужка → push. Закриваюча → pop і перевіряємо пару. Наприкінці стек має бути порожнім. O(n) / O(n)

```java
static boolean isValid(String s) {
    Deque<Character> stack = new ArrayDeque<>();
    Map<Character, Character> pairs = Map.of(')', '(', ']', '[', '}', '{');
    for (char c : s.toCharArray()) {
        if (pairs.containsValue(c)) stack.push(c);
        else if (stack.isEmpty() || stack.pop() != pairs.get(c)) return false;
    }
    return stack.isEmpty();
}
// "()[]{}" → true, "(]" → false
```

---

### LC 155 — Min Stack · Medium
**Ідея:** Другий стек зберігає поточний мінімум для КОЖНОГО рівня основного стека. O(1) на всі операції.

```java
class MinStack {
    Deque<Integer> stack = new ArrayDeque<>();
    Deque<Integer> mins  = new ArrayDeque<>();

    void push(int v)  { stack.push(v); mins.push(mins.isEmpty() ? v : Math.min(v, mins.peek())); }
    int  pop()        { mins.pop(); return stack.pop(); }
    int  top()        { return stack.element(); }
    int  getMin()     { return mins.element(); }
}
// push(3),push(1),push(2) → getMin()=1; pop()=2; pop()=1; getMin()=3
```

---

### LC 232 — Implement Queue using Stacks · Easy
**Ідея:** `in` приймає нові елементи, `out` віддає старі. Перекладання `in→out` розвертає порядок: LIFO+LIFO=FIFO. push O(1), pop/peek амортизовано O(1).

```java
class QueueWithTwoStacks {
    Deque<Integer> in = new ArrayDeque<>(), out = new ArrayDeque<>();

    void push(int v) { in.push(v); }
    int  pop()       { shift(); return out.pop(); }
    int  peek()      { shift(); return out.element(); }
    boolean isEmpty(){ return in.isEmpty() && out.isEmpty(); }

    private void shift() {
        if (out.isEmpty())
            while (!in.isEmpty()) out.push(in.pop());
    }
}
// push(1),push(2) → pop()=1; push(3) → peek()=2; pop()=2; pop()=3
```
