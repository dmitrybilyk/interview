Ways to remove duplicates from an array:

First ask the interviewer: **is the array sorted?**
and **does the order matter?**

| Folder              | Approach                | Time       | S   | Ord |
|---------------------|-------------------------|------------|-----|-----|
| `hash_set`          | HashSet + write ptr     | O(n)       | O(n)| yes |
| `stream_distinct`   | stream().distinct()     | O(n)       | O(n)| yes |
| `linked_hash_set`   | new LinkedHashSet(list) | O(n)       | O(n)| yes |
| `sort_two_pointers` | sort + 2 pointers       | O(n log n) | O(1)| no  |
| `sorted_input`      | 2 ptrs, pre-sorted      | O(n)       | O(1)| yes |

Default interview answer: `hash_set`.
No extra memory allowed: `sort_two_pointers`.
Input already sorted: `sorted_input` (LeetCode 26).
