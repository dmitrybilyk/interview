# CompletableFuture

An async result you can **chain**, unlike the old `Future`, where `get()` blocks and you can't attach
"what to do next".

## Main methods
| Method | Like | Use |
|---|---|---|
| `supplyAsync(() -> x)` / `runAsync(() -> ...)` | start | run a task in the background |
| `thenApply(f)` | `map` | transform the result |
| `thenAccept(c)` / `thenRun(r)` | `forEach` | use the result / just run something after |
| `thenCompose(f)` | `flatMap` | when `f` returns another CompletableFuture (dependent calls) |
| `thenCombine(other, (a, b) -> ...)` | zip | two **independent** tasks, combine both results |
| `allOf(f1, f2, ...)` / `anyOf(...)` | | wait for all / for the first |
| `exceptionally(ex -> fallback)` | catch | recover from an error |
| `handle((res, ex) -> ...)` | finally | gets the result or the error |
| `orTimeout`, `completeOnTimeout` | | Java 9 |
| `join()` / `get()` | | block and wait. `join` throws an unchecked exception |

## Important
- Without an executor argument, `*Async` methods use the **common ForkJoinPool**, which is shared by the
  whole app and has (CPU cores - 1) threads. For blocking I/O, pass your own executor:
  `supplyAsync(() -> callApi(), ioExecutor)`.
- `thenApply` vs `thenApplyAsync`: the first may run in the thread that completed the previous stage,
  the second always goes back to a pool.
- An exception skips the following stages until `exceptionally` / `handle`.

Demo: `CompletableFutureDemo`
