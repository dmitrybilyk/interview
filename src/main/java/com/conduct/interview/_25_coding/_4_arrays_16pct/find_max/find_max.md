Ways to find max element in an array:

| Folder            | Approach                     | Time       | Space |
|-------------------|------------------------------|------------|-------|
| `iterative`       | loop, keep current max       | O(n)       | O(1)  |
| `stream`          | Arrays.stream(arr).max()     | O(n)       | O(1)  |
| `stream` (List)   | stream.max(comparator)       | O(n)       | O(1)  |
| `sorting`         | sort, take last element      | O(n log n) | O(n)  |
| `collections_max` | Collections.max(list)        | O(n)       | O(n)  |
| `recursive`       | max(last, max(rest))         | O(n)       | O(n)† |

† `recursive` hits StackOverflowError on huge arrays.
`iterative` — default interview answer; start from `arr[0]`, not `0`.
`stream` returns `OptionalInt` — empty array handled explicitly.
`stream` (List) — Stream of objects needs a Comparator.
`sorting` — sort a copy; `Arrays.sort` mutates the input.
`collections_max` — needs `List<Integer>`; `Arrays.asList(int[])` is
  a trap — it returns `List<int[]>`, not `List<Integer>`.

Each folder: `FindMaxX.java` = solution,
`FindMaxXCheck.java` = empty TODO to practise.
