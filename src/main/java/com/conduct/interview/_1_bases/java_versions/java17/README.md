# Java 17 (2021, LTS)

The LTS that most projects moved to from 8/11. **Spring Boot 3 requires Java 17+.**

| Folder | Feature |
|---|---|
| `_1_sealed_classes` | `sealed` / `permits`: control who can extend a class |

What you get when upgrading 11 -> 17 (everything from 12-17 is final now):
switch expressions (14), text blocks (15), records + `instanceof` patterns + `Stream.toList` (16),
sealed classes (17), helpful NPE messages, ZGC/Shenandoah production-ready, `RandomGenerator` API,
and strong encapsulation of JDK internals (some old libraries need upgrades or `--add-opens`).
