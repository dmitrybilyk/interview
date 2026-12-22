# Virtual threads (Project Loom)

## The problem
A normal (**platform**) thread = an OS thread with ~1 MB of stack. You can have a few thousand of them.
In a thread-per-request server, a thread that waits for the DB or HTTP sits **blocked and does
nothing**, yet it still holds that OS thread. So the thread count limits throughput.
The old fix was reactive code (`WebFlux`, `CompletableFuture` chains), which is hard to write, read and debug.

## The solution
A **virtual thread** is a thread managed by the JVM, not the OS. It's cheap (a few hundred bytes,
created in microseconds), so you can run **millions** of them.
When a virtual thread blocks on I/O, the JVM **unmounts** it from its carrier (a real OS thread) and
runs another virtual thread on that carrier. The blocking looks normal in your code, but it costs almost nothing.

```java
Thread.ofVirtual().start(() -> ...);
Thread.startVirtualThread(() -> ...);
try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {   // one new virtual thread per task
    executor.submit(() -> callApi());
}
```

## Rules
- Good for **I/O-bound** work: many concurrent requests waiting on the network or DB.
  **Not** faster for CPU-bound work (there are still only N cores).
- **Don't pool them.** Create one per task; pooling is for expensive things, and these are cheap.
- **Limit access to scarce resources with a `Semaphore`,** not with a small pool: 1M virtual threads
  will happily open 1M DB connections.
- **Pinning:** in Java 21, a virtual thread blocking **inside `synchronized`** stays stuck to its carrier,
  so the carrier can't run others. Use `ReentrantLock` there. (Java 24 fixed this for `synchronized`.)
- Be careful with `ThreadLocal` caches: with millions of threads, each one has its own copy.
- The same `Thread` API, debuggers and stack traces work as before; virtual threads are always daemon threads.

## Interview one-liner
"Virtual threads let simple blocking thread-per-request code scale like reactive code, because blocking
a virtual thread doesn't block an OS thread."

Demo: `VirtualThreadsDemo`
