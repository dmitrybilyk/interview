# Big O — What It Is

**Big O shows how time or memory grows when the input (`n`) grows.** It is not milliseconds.

- **Time complexity:** how many operations.
- **Space complexity:** how much extra memory.
- Often you trade one for the other: a `HashMap` uses more memory but makes search faster.

## Which exist (fast → slow)

| Big O | Name | In simple words | Example | Steps for n = 1000 |
|---|---|---|---|---|
| **O(1)** | Constant | Size does not matter | Array by index, `HashMap.get` (average) | 1 |
| **O(log n)** | Logarithmic | Cut in half each step | Binary search | ~10 |
| **O(n)** | Linear | Look at each element once | Find max, linear search | 1000 |
| **O(n log n)** | Linearithmic | Good sorting | Merge sort, quick sort (average) | ~10 000 |
| **O(n²)** | Quadratic | Compare each with each | Bubble sort, two nested loops | 1 000 000 |
| **O(2ⁿ)** | Exponential | Each +1 doubles the work | Naive recursive Fibonacci | practically never ends |

## How to count

- One loop → O(n). Loop inside a loop → O(n²). Halving → O(log n).
- Two loops one after another → still O(n), constants are ignored.
- O(n² + n) → O(n²), only the biggest part matters.
- Two different inputs → O(n + m).

Next: [use cases](_2_use_cases.md)
