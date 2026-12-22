# Stream, Optional and Collectors additions

## Stream
| | |
|---|---|
| `takeWhile(p)` | take elements **while** p is true, stop at the first false |
| `dropWhile(p)` | skip elements while p is true, keep the rest |
| `Stream.iterate(seed, hasNext, next)` | like a `for` loop: `iterate(1, i -> i <= 100, i -> i * 2)` |
| `Stream.ofNullable(x)` | empty stream for null, a one-element stream otherwise |

`takeWhile` vs `filter`: `filter` checks **every** element; `takeWhile` **stops** at the first one that
fails. On sorted data it's faster and it works on infinite streams.

## Optional
| | |
|---|---|
| `ifPresentOrElse(c, r)` | do c if present, else run r |
| `or(() -> otherOptional)` | fallback to **another Optional** (vs `orElse`, which falls back to a value) |
| `stream()` | 0 or 1 element stream; `list.stream().map(this::find).flatMap(Optional::stream)` drops the empties |

## Collectors
- `filtering(p, downstream)`: filters **inside** each group, so empty groups are kept
- `flatMapping(f, downstream)`: flatMap inside each group

Demo: `StreamOptionalAdditionsDemo`
