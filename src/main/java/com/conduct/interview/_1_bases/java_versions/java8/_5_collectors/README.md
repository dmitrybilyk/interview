# Collectors

`collect(...)` is the terminal operation that builds a result: a List, Set, Map, String or number.
`Collectors` holds ready-made recipes for it.

## To a collection
| | |
|---|---|
| `toList()` | `ArrayList` (mutable in practice, but not guaranteed by the spec) |
| `toSet()` | `HashSet` |
| `toCollection(TreeSet::new)` | any collection you choose |
| `collectingAndThen(toList(), Collections::unmodifiableList)` | collect, then finish with a function |

## To a Map: `toMap`
```java
toMap(keyFn, valueFn)                         // duplicate key -> IllegalStateException!
toMap(keyFn, valueFn, (a, b) -> a + b)        // merge function decides what to do with duplicates
toMap(keyFn, valueFn, (a, b) -> a, LinkedHashMap::new)   // + choose the map type (keeps order)
```
Pitfalls:
- **Duplicate keys throw** unless you give a merge function.
- **A null value throws NPE** (it uses `Map.merge` inside).
- `toMap` gives one value per key; to get a **list** per key use `groupingBy` (see `_6_grouping`).

## To a String
`joining()`, `joining(", ")`, `joining(", ", "[", "]")`. Works only on `Stream<String>`, so `map` first.

## Numbers
| | |
|---|---|
| `counting()` | `Long` |
| `summingInt(f)` / `summingDouble(f)` | sum |
| `averagingInt(f)` | `Double` |
| `summarizingInt(f)` | count, sum, min, max, average in one pass |
| `minBy(cmp)` / `maxBy(cmp)` | `Optional<T>` |

These are mostly useful as **downstream** collectors inside `groupingBy`. For a whole stream,
`mapToInt(...).sum()` is simpler.

## partitioningBy
Splits into exactly two groups, `true` and `false`: `Map<Boolean, List<T>>`. Both keys are always present,
even when a group is empty. It also accepts a downstream collector: `partitioningBy(p, counting())`.

## collect vs reduce
`collect` is a **mutable** reduction: it fills a container. `reduce` combines **immutable** values
(numbers, strings). To build a collection, always use `collect`. See `_7_reduce`.

Demo: `CollectorsDemo`
