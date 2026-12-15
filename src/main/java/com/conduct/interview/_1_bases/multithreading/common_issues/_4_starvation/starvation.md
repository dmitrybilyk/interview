Starvation: a thread is ready to work, but **never (or very rarely) gets the resource it needs** -
CPU time, a lock or a pool thread - because other threads keep taking it.
Like waiting in a queue where others are always let in ahead of you.

Common causes:
- slow tasks occupy all the threads of a pool, so other tasks wait in the queue
- one thread holds a lock for too long
- an unfair lock: a new thread can grab it ahead of those already waiting
- high-priority threads take the CPU from a low-priority one

Fix:
- separate pools for slow and fast tasks
- keep `synchronized` blocks short, with no DB/HTTP calls inside
- a fair lock: `new ReentrantLock(true)` - the longest-waiting thread goes first (but it's slower)
- don't rely on thread priorities

Examples:
- `not_fixed/PoolStarvationDemo` - slow tasks take both pool threads, the quick task waits ~6s
- `fixed/FixedPoolStarvationDemo` - slow and quick tasks have separate pools, the quick one runs at once
- `StarvationDemo` - tries to cause starvation with priorities. On Linux it doesn't work: the JVM
  ignores `setPriority()` by default, so the "snail" runs as fast as the "rabbits"

**Deadlock vs starvation:** in a deadlock the threads wait for each other, and nobody moves.
In starvation the others work fine, and only the unlucky thread waits.
