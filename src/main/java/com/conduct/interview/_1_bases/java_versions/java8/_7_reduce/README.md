# reduce

Combines all elements into **one value** by applying a function again and again:
`((((identity + a) + b) + c) + d)`.

## Three forms
```java
// 1. identity + accumulator -> T
int sum = nums.stream().reduce(0, (acc, x) -> acc + x);       // or reduce(0, Integer::sum)

// 2. accumulator only -> Optional<T> (the stream may be empty)
Optional<Integer> max = nums.stream().reduce(Integer::max);

// 3. identity + accumulator + combiner -> U (the result type differs from the element type)
int totalLength = words.stream().reduce(0, (acc, w) -> acc + w.length(), Integer::sum);
```
- **identity:** the start value, and the result for an empty stream. `0` for sum, `1` for product, `""` for concat.
- **accumulator:** `(result so far, next element) -> new result`
- **combiner:** joins two partial results. It is **used only in parallel streams**, where each thread
  reduces its own chunk and then the chunks are combined.

## Rules (break them and parallel results are wrong)
1. **The identity must be neutral:** `identity op x == x`. With `reduce(10, Integer::sum)` in parallel,
   10 is added once **per chunk**, so you get 10 x (number of chunks) extra.
2. **The function must be associative:** `(a op b) op c == a op (b op c)`. Sum, product, min, max and
   string concat are associative. Subtraction is not: `reduce(0, (a, b) -> a - b)` gives a different
   result in parallel.
3. **No mutation:** the accumulator must return a **new** value, not change the accumulator object.

## The classic bug: mutating the identity
```java
orders.parallelStream().reduce(new Order(0), (acc, o) -> { acc.total += o.total; return acc; });
```
There is only **one** identity object, and every thread changes it at the same time, so the result is
wrong (a race condition). It even "works" with `stream()`, which hides the bug until someone adds
`parallel`.

**Fix:** use `collect` for mutable containers. It creates a **new container per thread**:
```java
orders.parallelStream().collect(Order::new, (acc, o) -> acc.total += o.total, (a, b) -> a.total += b.total);
```
Or simply: `orders.stream().mapToInt(o -> o.total).sum()`.

## When to use what
| Task | Best |
|---|---|
| sum / average / min / max of numbers | `mapToInt(...).sum()`, `.max()`: clearer than reduce |
| join strings | `collect(joining())`: reduce with `+` creates many strings |
| build a List / Map | `collect(...)`, **never** reduce |
| combine immutable values with a custom rule | `reduce` (e.g. merge two `BigDecimal`s, pick the "best" object) |

Demo: `ReduceDemo`
