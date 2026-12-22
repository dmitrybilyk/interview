# New String methods

| Method | What it does |
|---|---|
| `isBlank()` | true if empty **or only whitespace** (`isEmpty` checks only length 0) |
| `strip()` / `stripLeading()` / `stripTrailing()` | remove whitespace, **Unicode-aware** |
| `lines()` | `Stream<String>` of lines (handles `\n`, `\r\n`, `\r`) |
| `repeat(n)` | `"ab".repeat(3)` = `"ababab"` |

`strip()` vs `trim()`: `trim` removes only chars <= `'\u0020'` (ASCII space and control chars).
`strip` also removes Unicode spaces like `'\u2000'`. Prefer `strip`.

Demo: `StringMethodsDemo`
