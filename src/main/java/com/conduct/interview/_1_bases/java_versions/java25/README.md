# Java 22-25 (Java 25 = 2025, LTS)

The latest LTS. Everything from 22-25 that became **final** is listed here.
README only: this project builds with JDK 21, so these snippets wouldn't compile here.

| Feature | Final in | One line |
|---|---|---|
| Unnamed variables `_` | 22 | ignore what you don't need |
| Foreign Function & Memory API | 22 | call C code and use off-heap memory without JNI |
| Stream gatherers | 24 | your own intermediate stream operations |
| No pinning in `synchronized` | 24 | virtual threads no longer get stuck to the carrier |
| Module import declarations | 25 | `import module java.base;` |
| Compact source files, instance `main` | 25 | `void main() { ... }` with no class |
| Flexible constructor bodies | 25 | code before `super(...)` |
| Scoped values | 25 | an immutable, cheaper replacement for `ThreadLocal` |

Still in preview in 25: structured concurrency, primitive types in patterns.

---

## Unnamed variables and patterns `_` (22)
For variables you must declare but never use:
```java
try { ... } catch (NumberFormatException _) { return 0; }
map.forEach((_, value) -> System.out.println(value));
for (var _ : list) count++;
case Point(int x, _) -> x;                       // ignore the y component
case Circle _, Square _ -> "simple shape";       // match the type, no variable
```

## Stream gatherers (24)
`map`/`filter`/`flatMap` can't do "windows" or "stateful" steps. `gather()` adds custom intermediate operations.
```java
Stream.of(1, 2, 3, 4, 5).gather(Gatherers.windowFixed(2)).toList();    // [[1, 2], [3, 4], [5]]
Stream.of(1, 2, 3, 4).gather(Gatherers.windowSliding(2)).toList();     // [[1, 2], [2, 3], [3, 4]]
Stream.of(1, 2, 3).gather(Gatherers.scan(() -> 0, Integer::sum)).toList(); // running sum [1, 3, 6]
urls.stream().gather(Gatherers.mapConcurrent(10, this::fetch)).toList();   // at most 10 at once, on virtual threads
```

## Virtual threads: no more pinning on synchronized (24)
In Java 21, blocking inside `synchronized` pinned the virtual thread to its OS thread. In 24 the JVM
can unmount it there too, so the "replace synchronized with ReentrantLock" advice is no longer needed.

## Compact source files and instance main (25)
For scripts and learning: no class declaration, no `static`, no `String[] args`.
```java
// Hello.java, run with: java Hello.java
void main() {
    IO.println("Hello");                 // java.lang.IO: println / readln without System.out
}
```

## Module import declarations (25)
Import all the packages a module exports in one line:
```java
import module java.base;   // java.util.*, java.io.*, java.time.*, java.util.stream.* ...
```

## Flexible constructor bodies (25)
Statements are now allowed **before** `super(...)` / `this(...)`, as long as they don't use `this`.
Validate arguments before calling the parent constructor:
```java
class PositiveBig extends BigInteger {
    PositiveBig(long value) {
        if (value <= 0) throw new IllegalArgumentException("must be positive"); // before super: OK now
        super(String.valueOf(value));
    }
}
```

## Scoped values (25)
Pass context (user, request id, transaction) down the call stack without method parameters.
It's like `ThreadLocal`, but **immutable**, with a **clear lifetime** (only inside `run`), and cheap
with millions of virtual threads.
```java
static final ScopedValue<String> USER = ScopedValue.newInstance();

ScopedValue.where(USER, "anna").run(() -> handle());   // bound only inside run()

void handle() {
    System.out.println(USER.get());                     // "anna", deep in the call stack
}
```
`ThreadLocal` vs `ScopedValue`: `ThreadLocal` can be changed anywhere, leaks if you forget `remove()`,
and is copied to child threads. A scoped value can't be changed, disappears automatically, and is shared
cheaply.

## Structured concurrency (preview)
Treat several concurrent subtasks as **one unit**: if one fails, the others are cancelled; the scope
waits for all of them. It's the "virtual threads" version of `CompletableFuture.allOf`, with proper
cancellation.
