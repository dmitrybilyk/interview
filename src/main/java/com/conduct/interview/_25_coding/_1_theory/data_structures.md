A data structure is a storage that is used to store and organize data.
1. Linear data structures (elements are placed sequentially, elements
have connections to other elements):
- static (fixed memory size): array;
- dynamic (size can be changed at runtime): stack, queue, LinkedList.

2. None-linear data structures (it's not possible to traverse the 
structure in single run): 
- graph (nodes and edges which connect them) 
- tree
-- `binary tree` with at most 2 child nodes
-- `binary search tree` - left child has value smaller than parent node and
right child has bigger value
-- `ternary tree` with at most 3 child nodes
-- `ternary search tree`
-- `b-tree` - binary or whatever tree with more complex keys of nodes
-- `red-black tree` - with black top node, balancing is guaranteed by the
additional bit reserved for the color
- hashing data structure

## Cost of operations in Java

| Structure | Get / find | Add | Remove | Notes |
|---|---|---|---|---|
| `ArrayList` | by index O(1), by value O(n) | at the end O(1) amortized, in the middle O(n) | O(n), last element O(1) | Default list |
| `LinkedList` | O(n) | at the ends O(1), in the middle O(n) | at the ends O(1), otherwise O(n) | Rarely the best choice |
| `ArrayDeque` | first/last O(1), by value O(n) | at the ends O(1) amortized | at the ends O(1) | Default stack and queue, no `null` |
| `HashMap` / `HashSet` | O(1) average, O(log n) worst* | O(1) average | O(1) average | No order |
| `LinkedHashMap` | O(1) average | O(1) average | O(1) average | Insertion or access order (LRU cache) |
| `TreeMap` / `TreeSet` | O(log n) | O(log n) | O(log n) | Sorted; `floorKey`, `ceilingKey` |
| `PriorityQueue` | `peek` O(1), by value O(n) | O(log n) | `poll` O(log n), by value O(n) | Min-heap by default; iteration is not sorted |

\* Worst case is O(log n) when a full bucket has become a tree and the keys are `Comparable`.

**Which one to choose:** lookup by key -> `HashMap`; sorted keys or ranges -> `TreeMap`;
always need the smallest/largest -> `PriorityQueue`; stack or queue -> `ArrayDeque`;
everything else -> `ArrayList`.
