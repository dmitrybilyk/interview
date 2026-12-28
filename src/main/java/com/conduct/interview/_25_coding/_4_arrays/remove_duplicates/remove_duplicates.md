Ways to remove duplicates from an array:

First ask the interviewer: **is the array sorted?** and **does the order matter?**

| Folder | Approach | Time | Space | Order kept | When |
|---|---|---|---|---|---|
| `hash_set` | `HashSet` + write pointer + `Arrays.copyOf` | O(n) | O(n) | yes | Default interview answer |
| `stream_distinct` | `Arrays.stream(arr).distinct().toArray()` | O(n) | O(n) | yes | One-liner in real code |
| `linked_hash_set` | `new ArrayList<>(new LinkedHashSet<>(list))` | O(n) | O(n) | yes | Data is already a `List` |
| `sort_two_pointers` | `Arrays.sort` + read/write pointers | O(n log n) | O(1) | **no** | "No extra memory" |
| `sorted_input` | read/write pointers, no sort (LeetCode 26) | O(n) | O(1) | yes | Input already sorted |

