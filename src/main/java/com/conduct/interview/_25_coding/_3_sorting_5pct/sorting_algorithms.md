# Sorting Algorithms

## What to know for interviews

Just call Arrays.sort() or Collections.sort() — both are O(n log n).

What interviewers DO ask:
- "What is the time complexity?" — sorting costs O(n log n),
  which affects your overall answer.
- "Is this sort stable?" — stable means equal elements keep their
  original order (Merge Sort yes, Quick Sort no).
- "Can we do better than O(n log n)?" — yes, but only for
  integers with Counting Sort or Radix Sort.

Java internals (nice to know):
- Arrays.sort() on primitives → dual-pivot Quick Sort
- Arrays.sort() on objects / Collections.sort()
  → Timsort (merge + insertion hybrid), stable
- Timsort: splits into small runs → sorts each with Insertion Sort
  → merges runs with Merge Sort. Exploits partially sorted data.
  Also default sort in Python.

---

## Complexity comparison

| Algorithm      | Best       | Average    | Worst      | Space    | Stable |
|----------------|------------|------------|------------|----------|--------|
| Bubble Sort    | O(n)       | O(n²)      | O(n²)      | O(1)     | Yes    |
| Insertion Sort | O(n)       | O(n²)      | O(n²)      | O(1)     | Yes    |
| Selection Sort | O(n²)      | O(n²)      | O(n²)      | O(1)     | No     |
| Merge Sort     | O(n log n) | O(n log n) | O(n log n) | O(n)     | Yes    |
| Quick Sort     | O(n log n) | O(n log n) | O(n²)      | O(log n) | No     |

---

## Algorithms

**Bubble Sort** — O(n²)
Two nested loops. Inner loop compares adjacent elements and swaps
if left > right, bubbling the largest unsorted element to the right.
Inner loop bound shrinks by 1 each outer iteration.

**Insertion Sort** — O(n²), but O(n) if data is nearly sorted
Like sorting playing cards in your hand: you pick up each new card
and slide it left into the right spot among already-sorted cards.

  sorted | unsorted
  [1 3 5 | 2 4]
         ↑ take 2, slide left past 5, past 3 → insert after 1
  [1 2 3 5 | 4]
             ↑ take 4, slide left past 5 → insert after 3
  [1 2 3 4 5]

Used in production: Java's Timsort switches to Insertion Sort
for small subarrays (< 32 elements) because on small or nearly-sorted
data it beats Merge Sort due to lower overhead.

**Selection Sort** — O(n²)
Find the minimum of the unsorted part, swap it to the front.
Simpler than bubble sort but not stable.

**Merge Sort** — O(n log n), stable
Recursively split array into single elements, then merge pairs back
in sorted order. Preferred when stability matters or sorting linked
lists (no random access needed).

**Quick Sort** — O(n log n) average, O(n²) worst
Choose a pivot, partition: all smaller elements left, larger right.
Recursively sort both sides. Fast in practice due to cache locality.
Worst case (O(n²)) happens with bad pivot choice (e.g. already
sorted array + first element as pivot).
