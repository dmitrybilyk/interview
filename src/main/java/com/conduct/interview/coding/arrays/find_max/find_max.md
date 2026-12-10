Ways to find max element in an array:

| Folder | Approach | Time | Space | Notes |
|---|---|---|---|---|
| `iterative` | Loop, keep current max | O(n) | O(1) | Default interview answer. Start from `arr[0]`, not `0` |
| `stream` | `Arrays.stream(arr).max()` | O(n) | O(1) | Returns `OptionalInt` — empty array handled explicitly |
| `stream` (List) | `list.stream().max(Integer::compare)` | O(n) | O(1) | `FindMaxStreamList.java` — Stream of objects needs a Comparator |
| `sorting` | Sort, take last | O(n log n) | O(n) | Slower; sort a copy, `Arrays.sort` mutates the input |
| `collections_max` | `Collections.max(list)` | O(n) | O(n) | Needs `List<Integer>` (boxing); `Arrays.asList(int[])` is a trap |
| `recursive` | `max(last, max(rest))` | O(n) | O(n) stack | StackOverflowError on huge arrays |

Each folder: `FindMaxX.java` = solution, `FindMaxXCheck.java` = empty TODO to practise.
