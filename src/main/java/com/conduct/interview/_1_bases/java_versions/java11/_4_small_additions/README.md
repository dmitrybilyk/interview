# Small but handy additions

| | |
|---|---|
| `Predicate.not(p)` | `filter(not(String::isBlank))`, which reads better than `filter(s -> !s.isBlank())` |
| `var` in lambda params | `(var a, var b) -> a + b`; useful only to add annotations: `(@NonNull var s) -> ...` |
| `Collection.toArray(IntFunction)` | `list.toArray(String[]::new)` instead of `list.toArray(new String[0])` |
| `Optional.isEmpty()` | the opposite of `isPresent()` |
| `java Hello.java` | run a single source file **without** `javac` (good for scripts and quick tests) |

Demo: `SmallAdditionsDemo`
