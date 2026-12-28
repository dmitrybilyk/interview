# Big O — Use Cases

## Search

| Algorithm | Time | When |
|---|---|---|
| Linear search | O(n) | Data is **not sorted** |
| Binary search | O(log n) | Data is **sorted** |
| `HashMap` lookup | O(1) average | Many searches by key |

## Sorting

| Algorithm | Average | Worst | Memory | Remember |
|---|---|---|---|---|
| Quick sort | O(n log n) | O(n²) | O(log n) | Fast in practice, not stable |
| Merge sort | O(n log n) | O(n log n) | O(n) | Always predictable, stable, needs memory |
| Insertion sort | O(n²) | O(n²) | O(1) | O(n) if almost sorted |
| Bubble sort | O(n²) | O(n²) | O(1) | Only for learning |

Stable = equal elements keep their original order.

## How to make it faster

| Slow | Better | Result |
|---|---|---|
| Nested loop to find a pair | `HashMap` | O(n²) → O(n) |
| Nested loop, sorted array | Two pointers | O(n²) → O(n) |
| Checking every substring | Sliding window | O(n²) → O(n) |
| Linear search, sorted data | Binary search | O(n) → O(log n) |
| Sorting to get top K | Heap of size K | O(n log n) → O(n log k) |
| Recursion repeats the same calls | Save results (memoization) | O(2ⁿ) → O(n) |

Java collections costs: [data_structures.md](../data_structures.md)
