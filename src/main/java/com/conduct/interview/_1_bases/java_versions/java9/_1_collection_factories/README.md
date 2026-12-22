# Collection factory methods

```java
List<String> list = List.of("a", "b", "c");
Set<Integer> set = Set.of(1, 2, 3);
Map<String, Integer> map = Map.of("one", 1, "two", 2);               // up to 10 pairs
Map<String, Integer> big = Map.ofEntries(Map.entry("one", 1), ...);  // any number
```

The collections they return are:
- **Immutable:** `add`, `remove` and `set` throw `UnsupportedOperationException`.
- **Null-hostile:** a `null` element, key or value throws NPE. Even `list.contains(null)` throws.
- **Duplicate-hostile:** `Set.of(1, 1)` and `Map.of("a", 1, "a", 2)` throw `IllegalArgumentException`.
- **In random order** for `Set.of` / `Map.of`: the order changes between JVM runs, on purpose.

## vs Arrays.asList and Collections.unmodifiableList
| | `Arrays.asList` | `Collections.unmodifiableList(x)` | `List.of` |
|---|---|---|---|
| add/remove | no | no | no |
| set(i, v) | **yes** | no | no |
| null | yes | yes | **no** |
| changes when the source changes | yes (it's a view of the array) | **yes** (it's a view) | no, it's a real copy |

To get a truly immutable copy of an existing list, use `List.copyOf(list)` (Java 10).

Demo: `CollectionFactoriesDemo`
