# Java 8 (2014, LTS)

The biggest release in Java's history: it brought functional programming to Java.

| # | Folder | Topic | Must know for interviews |
|---|---|---|---|
| 1 | `_1_lambdas` | lambdas, functional interfaces, method references | `Function`, `Predicate`, `Supplier`, `Consumer`; effectively final |
| 2 | `_2_default_methods` | default and static methods in interfaces | why they were added; the diamond problem |
| 3 | `_3_optional` | `Optional` | `map`/`flatMap`, `orElse` vs `orElseGet`, return types only |
| 4 | `_4_streams` | Stream API basics | lazy, intermediate vs terminal, `map` vs `flatMap`, parallel |
| 5 | `_5_collectors` | `Collectors` | `toMap` duplicate keys, `joining`, `partitioningBy` |
| 6 | `_6_grouping` | `groupingBy` | downstream collectors, multi-level, typical tasks |
| 7 | `_7_reduce` | `reduce` | identity, associativity, the mutation bug, reduce vs collect |
| 8 | `_8_map_methods` | `computeIfAbsent`, `merge`, `compute`... | which one to use when, null removes the key |
| 9 | `_9_date_time` | `java.time` | immutable, `Instant` vs `LocalDateTime` |
| 10 | `_10_completable_future` | `CompletableFuture` | `thenApply`/`thenCompose`/`thenCombine`, own executor for I/O |

Also in Java 8 (good to name): `String.join`, `Base64`, `StampedLock`, `LongAdder`,
`ConcurrentHashMap` rework (no segments, CAS + synchronized per bin), and **Metaspace** replacing PermGen.

Suggested order: 1 -> 4 -> 5 -> 6 -> 7 -> 8, then the rest.
Every folder has a `README.md` and a runnable `*Demo.java` with the expected output in comments.
