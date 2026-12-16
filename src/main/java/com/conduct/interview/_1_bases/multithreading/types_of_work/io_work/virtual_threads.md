# Virtual threads
Lightweight threads managed by the **JVM**, not the OS. Final in **Java 21** (preview in 19 and 20).

### Why they are needed
A platform (regular) thread is an OS thread: it takes a lot of memory, so you can have only
thousands of them. With I/O they mostly wait, and once they are all busy, new requests queue up.
Virtual threads are cheap, so you can have **one per task**, even a million, and keep simple
blocking code instead of callbacks or reactive code.

### How they work
A virtual thread runs on a real thread, called a **carrier**. There are about as many carriers as cores.
When the virtual thread blocks (HTTP, DB, `sleep`), it leaves its carrier, and the carrier runs
another one. When the response arrives, it continues on any free carrier.

| | Platform thread | Virtual thread |
|---|---|---|
| Managed by | OS | JVM |
| Cost | expensive, so use a pool | cheap, create one per task |
| How many | thousands | millions |
| Good for | CPU work | I/O (waiting) |

### What to remember
- They **don't make code faster**. They let more tasks wait at the same time.
- No benefit for CPU-heavy work: the number of cores stays the same.
- **Don't pool them.** To protect a DB or an API, use a `Semaphore`.
- **Pinning:** in Java 21-23, blocking inside `synchronized` also blocks the carrier. Use
  `ReentrantLock` there. Fixed in Java 24.
- Spring Boot 3.2+: `spring.threads.virtual.enabled=true`

### Examples
- `CreateVirtualThreadDemo` - ways to start one
- `PlatformVsVirtualDemo` - 1000 calls: ~10 s with 100 platform threads, ~1 s with virtual ones
- `CarrierThreadsDemo` - 10 000 virtual threads run on only a few real threads
- `LimitConcurrencyDemo` - limit DB calls with a `Semaphore`
