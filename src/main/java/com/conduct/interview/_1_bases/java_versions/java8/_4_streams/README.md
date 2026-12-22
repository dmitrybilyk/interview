# Streams: the basics

A **stream** is a pipeline that processes a sequence of elements:
**source -> zero or more intermediate operations -> one terminal operation**.

```java
List<String> result = names.stream()          // source
        .filter(n -> n.length() > 3)          // intermediate (lazy)
        .map(String::toUpperCase)             // intermediate (lazy)
        .collect(Collectors.toList());        // terminal: runs everything
```

## Key properties
- **Lazy:** intermediate operations do nothing until a terminal operation is called.
- **One element at a time:** each element goes through the whole pipeline (filter -> map -> ...) before
  the next one, so it isn't "filter everything, then map everything".
- **Short-circuit:** `findFirst`, `anyMatch` and `limit` stop as soon as they have the answer, so a stream
  can even be infinite.
- **Single use:** a stream can be consumed only once. A second terminal call throws `IllegalStateException`.
- **Doesn't change the source:** it produces a new result.

## Create
`list.stream()`, `Stream.of(a, b, c)`, `Arrays.stream(array)`, `IntStream.range(0, 5)` (0..4),
`IntStream.rangeClosed(1, 5)` (1..5), `Stream.iterate(1, x -> x * 2)` (infinite), `Stream.generate(supplier)`,
`Files.lines(path)`, `"abc".chars()`

## Intermediate operations (return a Stream)
| | |
|---|---|
| `filter(p)` | keep elements that match |
| `map(f)` | transform each element: 1 -> 1 |
| `flatMap(f)` | each element -> a stream, then flatten: 1 -> many. `List<List<T>>` -> `Stream<T>` |
| `distinct()` | remove duplicates (uses `equals`/`hashCode`) |
| `sorted()` / `sorted(comparator)` | sort (stateful: needs all elements first) |
| `limit(n)` / `skip(n)` | take first n / drop first n |
| `peek(c)` | look at elements while they pass (for debugging) |
| `mapToInt(f)` | go to `IntStream` (no boxing, has `sum()`, `average()`) |
| `boxed()` | `IntStream` -> `Stream<Integer>` |

## Terminal operations (produce a result)
| | |
|---|---|
| `collect(collector)` | to a List / Set / Map / String... see `_5_collectors`, `_6_grouping` |
| `forEach(c)` | do something with each element |
| `reduce(...)` | combine all into one value, see `_7_reduce` |
| `count()`, `min(cmp)`, `max(cmp)` | |
| `anyMatch` / `allMatch` / `noneMatch` | boolean answers, short-circuit |
| `findFirst()` / `findAny()` | `Optional<T>`; `findAny` is faster in parallel |
| `toArray()` | |
| `sum()`, `average()`, `summaryStatistics()` | only on `IntStream` / `LongStream` / `DoubleStream` |

## map vs flatMap
```java
List<List<Integer>> nested = [[1, 2], [3], [4, 5]];
nested.stream().map(List::size)            // [2, 1, 2]
nested.stream().flatMap(List::stream)      // [1, 2, 3, 4, 5]
```

## Parallel streams
`list.parallelStream()` splits the work across threads of the common `ForkJoinPool`.
- Helps only for **large** data with **CPU-heavy** work and no shared state.
- Don't use it for I/O (DB, HTTP calls): it blocks the shared pool for the whole app.
- Lambdas must be stateless: no adding to an outside `ArrayList` (that's a race condition). Use `collect`.
- `forEach` order is random; use `forEachOrdered` if order matters.

## Interview questions
- *Intermediate vs terminal?* Intermediate is lazy and returns a stream; terminal runs the pipeline.
- *Why does nothing print with only `peek`/`map` and no terminal op?* Laziness.
- *Stream vs Collection?* A collection stores data; a stream describes a computation over data, once.

Demo: `StreamsDemo`
