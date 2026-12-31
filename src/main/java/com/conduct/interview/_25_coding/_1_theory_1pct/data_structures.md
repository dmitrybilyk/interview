A data structure is a storage that is used to store and organize data.

1. Linear data structures (elements are placed sequentially):
- static (fixed memory size): array
- dynamic (size can be changed at runtime): stack, queue, LinkedList

2. Non-linear data structures (can't traverse in a single run):
- graph (nodes and edges which connect them)
- tree
  -- `binary tree` with at most 2 child nodes
  -- `binary search tree` — left child smaller, right child bigger
  -- `ternary tree` with at most 3 child nodes
  -- `b-tree` — multi-key nodes, used in DB indexes
  -- `red-black tree` — self-balancing BST
- hashing data structure

## Cost of operations in Java

| Structure          | Get           | Add       | Remove      |
|--------------------|---------------|-----------|-------------|
| `ArrayList`        | O(1) idx      | O(1)† end | O(n)        |
|                    | O(n) val      | O(n) mid  | last: O(1)  |
| `LinkedList`       | O(n)          | O(1) ends | O(1) ends   |
| `ArrayDeque`       | O(1) ends     | O(1)†     | O(1) ends   |
|                    | O(n) val      |           |             |
| `HashMap/HashSet`  | O(1) avg      | O(1) avg  | O(1) avg    |
| `LinkedHashMap`    | O(1) avg      | O(1) avg  | O(1) avg    |
| `TreeMap/TreeSet`  | O(log n)      | O(log n)  | O(log n)    |
| `PriorityQueue`    | peek: O(1)    | O(log n)  | poll: O(log n)|
|                    | val: O(n)     |           | val: O(n)   |

† = amortized.
HashMap worst case O(log n) when bucket becomes a tree.
LinkedHashMap keeps insertion or access order — use for LRU cache.
PriorityQueue: peek = min element O(1); iteration is NOT sorted.
TreeMap: also has floorKey(), ceilingKey() for range queries.

**Which to choose:**
- Lookup by key → `HashMap`
- Sorted keys or ranges → `TreeMap`
- Always need the smallest/largest → `PriorityQueue`
- Stack or queue → `ArrayDeque`
- Everything else → `ArrayList`
