`Future` is a placeholder for a result that will be available later. `executor.submit(task)` returns
immediately with a `Future`; the task runs in the background. `future.get()` blocks until the
result is ready (or throws if the task failed). `future.isDone()` checks without blocking.

Downside: `get()` has no way to combine/chain with other futures - that's what
`CompletableFuture` is for.

### Exceptions
If the task throws, nothing happens right away: no crash, no stack trace. The exception is
**stored inside the `Future`**, the same way a normal result would be.

`isDone()` returns `true` whether the task succeeded or failed, so it can't tell you which one
happened.

You only see the exception when you call `get()`. It's re-thrown **in the thread that called
`get()`** (not the worker thread), wrapped in one of these:

- `ExecutionException` - the task itself threw; real exception is `e.getCause()`
- `InterruptedException` - the calling thread (not the task) was interrupted while blocked in `get()`
- `CancellationException` (unchecked) - the task was cancelled via `future.cancel(...)` (true or false)

Gotcha: if a task submitted via `submit()` throws and you never call `get()` on its `Future`,
the exception is silently swallowed - no log, no crash, nothing. (Tasks run via `execute()`
instead go to the thread's `UncaughtExceptionHandler` and print a stack trace, so at least
that's visible - `submit()` without `get()` is the dangerous, silent case.)

### Waiting
- `get()` - waits forever.
- `get(timeout, unit)` - throws `TimeoutException` after the timeout. It only stops the *waiting*:
  the task keeps running, so call `cancel(true)` if you don't need it anymore.
- `isDone()` - non-blocking check. True for success, failure **and** cancellation.
- Java 19+: `state()` (RUNNING / SUCCESS / FAILED / CANCELLED), `resultNow()`, `exceptionNow()` -
  non-blocking, and `exceptionNow()` gives the original exception, not wrapped.

### Cancellation
- Task still in the queue -> `cancel(false)` is enough; it never runs.
- Task running -> `cancel(true)` interrupts the thread; `cancel(false)` lets it finish.
- Task already finished -> `cancel()` returns `false`, nothing changes.
- After a successful cancel: `isCancelled()` and `isDone()` are true, `get()` throws `CancellationException`.
- `cancel(true)` does **not** kill the thread - it only sets the interrupt flag. A task stops only if
  it reacts to it (`sleep()`/`wait()`/`take()` throw `InterruptedException`, loops check
  `Thread.currentThread().isInterrupted()`). Otherwise it runs to the end and its result is thrown away.

### Many futures at once
- `invokeAll(tasks)` - waits for **all**; Futures come back in task order. With a timeout, unfinished ones are cancelled.
- `invokeAny(tasks)` - returns the value of the **first successful** task, cancels the rest.
  Throws `ExecutionException` only if all fail.
- `ExecutorCompletionService` - `take()` gives Futures in **completion** order, so a slow first
  task doesn't hold up the results that are already ready.

### Examples (each one has its own `main`)
| Folder | Demo | Shows |
|---|---|---|
| `_1_basics` | `SubmitAndGetDemo` | submit returns at once, `get()` blocks, `isDone()` |
| | `ParallelTasksDemo` | 3 x 2s tasks finish in ~2s |
| | `CallableVsRunnableDemo` | `Callable` vs `Runnable` vs `submit(Runnable, result)` |
| | `SequentialByMistakeDemo` | `get()` right after each `submit()` -> 6s instead of 2s |
| | `FutureTaskDemo` | `FutureTask` is both a `Runnable` and a `Future` |
| `_2_waiting` | `GetWithTimeoutDemo` | `get(timeout)`, the task keeps running after the timeout |
| | `IsDonePollingDemo` | polling with `isDone()` |
| | `StateAndResultNowDemo` | `state()`, `resultNow()`, `exceptionNow()` (Java 19+) |
| `_3_exceptions` | `ExecutionExceptionDemo` | exception stored, `isDone()` true, `getCause()` |
| | `SwallowedExceptionDemo` | `submit()` without `get()` loses the exception, `execute()` doesn't |
| | `InterruptedWhileWaitingDemo` | the *waiting* thread is interrupted, not the task |
| `_4_cancellation` | `CancelRunningTaskDemo` | `cancel(true)`, `CancellationException` |
| | `CancelNeedsCooperationDemo` | a task that ignores interrupts keeps running |
| | `CancelBeforeStartDemo` | cancel a queued task, or cancel too late |
| `_5_many_futures` | `InvokeAllDemo` | `invokeAll`, with and without a timeout |
| | `InvokeAnyDemo` | `invokeAny`, first success wins |
| | `CompletionServiceDemo` | results in completion order |
| `_6_limitations` | `NoChainingDemo` | Future must block; `CompletableFuture` chains |
