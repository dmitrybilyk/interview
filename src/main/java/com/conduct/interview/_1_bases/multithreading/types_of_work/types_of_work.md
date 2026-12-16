How many threads you need depends on the work: **is the thread calculating or waiting?**

| Type | What the thread does | Examples | Threads |
|---|---|---|---|
| `cpu_heavy` | calculates all the time | image processing, encryption, sorting big data | about the number of CPU cores |
| `io_work` | mostly waits for a response | HTTP calls, DB queries, files | many more than cores, or virtual threads |

**Why?** A core runs one thread at a time. Calculating threads keep all the cores busy, so extra
threads only add switching. Waiting threads leave the core free, so others can use it.

### Java doesn't choose the right size for you
- `parallelStream()`, `supplyAsync(task)` - common pool, cores - 1 threads: fine for CPU work
- `newFixedThreadPool(n)` - you choose `n`
- `newCachedThreadPool()`, `new Thread()` - practically no limit: bad for CPU work

```java
int cores = Runtime.getRuntime().availableProcessors();       // don't hardcode the number
ExecutorService cpuPool = Executors.newFixedThreadPool(cores);
ExecutorService ioPool = Executors.newVirtualThreadPerTaskExecutor(); // Java 21+
```

### Other ways to organize work
- `parallel_tasks` - one big task split into pieces that run at the same time (usually CPU work)
- `reactive__event_driven_tasks` - a thread is used only when something happens (message, click)
- `scheduled_delayed_tasks` - work that runs later or repeatedly
