# Unmodifiable copies and orElseThrow()

| | |
|---|---|
| `List.copyOf(c)`, `Set.copyOf(c)`, `Map.copyOf(m)` | an immutable **copy**; it doesn't change when the source changes. No nulls allowed |
| `Collectors.toUnmodifiableList()` / `Set()` / `Map()` | collect straight into an immutable collection |
| `Optional.orElseThrow()` | the same as `get()`, but the name says it may throw. Prefer it over `get()` |

`copyOf` doesn't copy if the source is already an immutable `List.of`; it returns the same object.

Demo: `UnmodifiableCopiesDemo`
