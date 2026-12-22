# Java 21 (2023, LTS)

| Folder | Feature |
|---|---|
| `_1_virtual_threads` | lightweight threads: millions of them, blocking code that scales |
| `_2_switch_pattern_matching` | `case Circle c ->`, `case null`, guards with `when` |
| `_3_record_patterns` | take a record apart: `if (o instanceof Point(int x, int y))` |
| `_4_sequenced_collections` | `getFirst()`, `getLast()`, `reversed()` on List, Deque, LinkedHashSet/Map |

Also: **Generational ZGC**, a key encapsulation API, and previews of string templates (later dropped),
structured concurrency, scoped values and unnamed variables.
Spring Boot 3.2+: `spring.threads.virtual.enabled=true` runs request handling on virtual threads.
