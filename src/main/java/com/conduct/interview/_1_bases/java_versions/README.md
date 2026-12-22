# Java versions: what each one added

One folder per version, one subfolder per feature. Each feature folder has a short `README.md` and a
runnable `*Demo.java` with the expected output in comments.
**LTS** (long-term support) versions are the ones companies actually run: **8, 11, 17, 21, 25**.

| Version | Year | Key features |
|---|---|---|
| [**8** LTS](java8/README.md) | 2014 | lambdas, Stream API, `Optional`, `Collectors` / `groupingBy`, `reduce`, Map `compute`/`merge`, `java.time`, `CompletableFuture`, default methods |
| [9](java9/README.md) | 2017 | `List.of`/`Map.of`, modules, `takeWhile`/`dropWhile`, `Optional.or`/`stream`, private interface methods, JShell |
| [10](java10/README.md) | 2018 | `var`, `List.copyOf`, `toUnmodifiableList` |
| [**11** LTS](java11/README.md) | 2018 | String `isBlank`/`strip`/`lines`/`repeat`, `Files.readString`, `HttpClient`, `Predicate.not`; Java EE modules removed |
| [14](java14/README.md) | 2020 | switch expressions, helpful NPE messages |
| [15](java15/README.md) | 2020 | text blocks |
| [16](java16/README.md) | 2021 | records, pattern matching for `instanceof`, `Stream.toList()` |
| [**17** LTS](java17/README.md) | 2021 | sealed classes; baseline for Spring Boot 3 |
| [**21** LTS](java21/README.md) | 2023 | virtual threads, switch pattern matching, record patterns, sequenced collections |
| [**25** LTS](java25/README.md) | 2025 | `_` unnamed variables, stream gatherers, scoped values, `void main()`, code before `super()` (README only: needs JDK 25) |

12 and 13 only had previews of features that became final in 14-16, so they have no folder.

## Typical interview questions
- *What changed in Java 8?* Lambdas and streams; also `Optional`, `java.time`, default methods.
- *Why upgrade from 8/11 to 17/21?* Records, sealed classes, switch patterns, text blocks, better GCs
  (ZGC, G1 improvements), virtual threads (21), and Spring Boot 3 requires 17.
- *Record vs class? Sealed vs final?* See `java16/_1_records`, `java17/_1_sealed_classes`.
- *What are virtual threads and when don't they help?* See `java21/_1_virtual_threads`.
