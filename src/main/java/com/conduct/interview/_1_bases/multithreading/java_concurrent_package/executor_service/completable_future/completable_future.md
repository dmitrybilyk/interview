`CompletableFuture` is a `Future` you can build a pipeline on: instead of blocking on `get()`,
you say what should happen **when the result is ready**.

```java
CompletableFuture.supplyAsync(() -> loadUser(id), executor) // run in the background
        .thenApply(user -> user.getEmail())                 // transform the result
        .exceptionally(ex -> "unknown")                     // fallback if something failed
        .thenAccept(email -> System.out.println(email));    // use the result
```

### 1. Chaining
- `supplyAsync` - start a task that returns a value (`runAsync` - no value)
- `thenApply` - transform the result (like `map`)
- `thenAccept` - consume the result, return nothing

### 2. Combining two futures
- `thenCompose` - the second call **depends on** the first (like `flatMap`): find user -> find their orders
- `thenCombine` - the calls are **independent**, run in parallel, then merge: price + delivery

### 3. Many futures
- `allOf` - wait for all. Returns `Void`, so take each result with `join()` afterwards
- `anyOf` - the first one to complete wins

### 4. Exceptions
A failure skips the next `thenApply`/`thenAccept` steps until something handles it:
- `exceptionally(ex -> fallback)` - runs only on failure
- `handle((result, ex) -> ...)` - runs always, on success or failure

### 5. Which thread runs it
- By default: the shared `ForkJoinPool.commonPool()`. Its threads are daemon, so they don't keep the JVM alive.
- For blocking work (DB, HTTP) pass your own executor: `supplyAsync(task, executor)`.

### Common questions
- **`Future` vs `CompletableFuture`?** `Future` can only block on `get()`. `CompletableFuture` adds
  callbacks, combining and error handling.
- **`get()` vs `join()`?** Both block. `get()` throws checked exceptions (`ExecutionException`),
  `join()` throws unchecked `CompletionException`.

### Examples
| Folder | Demo |
|---|---|
| `_1_chaining` | `CompletableFutureDemo`, `CompletableFutureCallbackDemo` |
| `_2_combining` | `ThenComposeDemo`, `ThenCombineDemo` |
| `_3_many_futures` | `CompletableFutureParallelDemo` (`allOf`), `AnyOfDemo` |
| `_4_exceptions` | `CompletableFutureExceptionDemo` |
| `_5_executor` | `CustomExecutorDemo` |
